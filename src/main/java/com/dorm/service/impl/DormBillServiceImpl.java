package com.dorm.service.impl;

import com.dorm.entity.DormBill;
import com.dorm.entity.DormMember;
import com.dorm.mapper.DormBillMapper;
import com.dorm.mapper.DormMemberMapper;
import com.dorm.service.DormBillService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DormBillServiceImpl implements DormBillService {

    // 一句话记账里抓金额：支持 24、24.5 这类写法
    private static final Pattern MONEY = Pattern.compile("(\\d+(?:\\.\\d{1,2})?)");

    @Autowired
    private DormBillMapper dormBillMapper;

    @Autowired
    private DormMemberMapper dormMemberMapper;

    @Override
    public List<DormBill> list(Integer dormId) {
        return dormBillMapper.selectByDormId(dormId);
    }

    @Override
    public void add(DormBill bill) {
        if (bill.getName() == null || bill.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("请填写开支项目");
        }
        if (bill.getMoney() == null || bill.getMoney().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
        if (bill.getPayer() == null || bill.getPayer().trim().isEmpty()) {
            throw new IllegalArgumentException("请选择垫付人");
        }
        // 没选分摊人数就按宿舍实际人数平摊
        if (bill.getSplitCount() == null || bill.getSplitCount() <= 0) {
            bill.setSplitCount(dormMemberMapper.countByDormId(bill.getDormId()));
        }
        if (bill.getBillDate() == null || bill.getBillDate().trim().isEmpty()) {
            bill.setBillDate(DateTimeUtil.today());
        }
        if (bill.getCategory() == null || bill.getCategory().trim().isEmpty()) {
            bill.setCategory("日用品");
        }
        dormBillMapper.insert(bill);
    }

    @Override
    public void update(DormBill bill) {
        dormBillMapper.update(bill);
    }

    @Override
    public void remove(Integer id) {
        dormBillMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> settlement(Integer dormId) {
        List<DormMember> members = dormMemberMapper.selectByDormId(dormId);
        if (members.isEmpty()) {
            throw new IllegalArgumentException("宿舍还没有成员，无法结算");
        }
        List<DormBill> bills = dormBillMapper.selectByDormId(dormId);

        // 第一遍：算出每人垫付了多少、应该摊多少
        Map<String, BigDecimal> paid = new LinkedHashMap<String, BigDecimal>();
        Map<String, BigDecimal> owed = new LinkedHashMap<String, BigDecimal>();
        for (DormMember m : members) {
            paid.put(m.getName(), BigDecimal.ZERO);
            owed.put(m.getName(), BigDecimal.ZERO);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DormBill b : bills) {
            BigDecimal money = b.getMoney() == null ? BigDecimal.ZERO : b.getMoney();
            total = total.add(money);
            if (b.getPayer() != null && paid.containsKey(b.getPayer())) {
                paid.put(b.getPayer(), paid.get(b.getPayer()).add(money));
            }
            int count = b.getSplitCount() != null && b.getSplitCount() > 0 ? b.getSplitCount() : members.size();
            BigDecimal per = money.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            for (DormMember m : members) {
                owed.put(m.getName(), owed.get(m.getName()).add(per));
            }
        }

        // 第二遍：净额 = 垫付 - 应摊，正数是别人欠他，负数是欠别人
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> creditors = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> debtors = new ArrayList<Map<String, Object>>();
        for (DormMember m : members) {
            BigDecimal p = paid.get(m.getName());
            BigDecimal o = owed.get(m.getName());
            BigDecimal net = p.subtract(o).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("name", m.getName());
            row.put("paid", p.setScale(2, RoundingMode.HALF_UP));
            row.put("owed", o.setScale(2, RoundingMode.HALF_UP));
            row.put("net", net);
            items.add(row);

            if (net.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> c = new LinkedHashMap<String, Object>();
                c.put("name", m.getName());
                c.put("amount", net);
                creditors.add(c);
            } else if (net.compareTo(BigDecimal.ZERO) < 0) {
                Map<String, Object> d = new LinkedHashMap<String, Object>();
                d.put("name", m.getName());
                d.put("amount", net.negate());
                debtors.add(d);
            }
        }

        // 第三遍：贪心配对，金额大的先结，转账笔数最少
        Comparator<Map<String, Object>> byAmountDesc = (a, b) -> ((BigDecimal) b.get("amount")).compareTo((BigDecimal) a.get("amount"));
        creditors.sort(byAmountDesc);
        debtors.sort(byAmountDesc);

        List<Map<String, Object>> transfers = new ArrayList<Map<String, Object>>();
        int i = 0;
        int j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            Map<String, Object> debtor = debtors.get(i);
            Map<String, Object> creditor = creditors.get(j);
            BigDecimal debt = (BigDecimal) debtor.get("amount");
            BigDecimal credit = (BigDecimal) creditor.get("amount");
            BigDecimal amount = debt.min(credit).setScale(2, RoundingMode.HALF_UP);
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> t = new LinkedHashMap<String, Object>();
                t.put("from", debtor.get("name"));
                t.put("to", creditor.get("name"));
                t.put("amount", amount);
                transfers.add(t);
            }
            BigDecimal leftDebt = debt.subtract(amount);
            BigDecimal leftCredit = credit.subtract(amount);
            // 余额小于一分钱就当结清，避免浮点尾巴导致来回转
            if (leftDebt.compareTo(new BigDecimal("0.01")) < 0) {
                i++;
            } else {
                debtor.put("amount", leftDebt);
            }
            if (leftCredit.compareTo(new BigDecimal("0.01")) < 0) {
                j++;
            } else {
                creditor.put("amount", leftCredit);
            }
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("total", total.setScale(2, RoundingMode.HALF_UP));
        result.put("each", total.divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP));
        result.put("memberCount", members.size());
        result.put("items", items);
        result.put("transfers", transfers);
        return result;
    }

    @Override
    public Map<String, Object> parseText(String text, Integer dormId) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("请输入一句话，例如：买洗衣液 24 元 张三付");
        }
        String s = text.trim();

        Matcher matcher = MONEY.matcher(s);
        BigDecimal money = null;
        if (matcher.find()) {
            money = new BigDecimal(matcher.group(1));
        }
        if (money == null) {
            throw new IllegalArgumentException("句子里没有找到金额，请写上数字，例如 24 元");
        }
        if (money.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }

        // 在句子里找本宿舍成员的名字，命中的就是垫付人
        List<DormMember> members = dormMemberMapper.selectByDormId(dormId);
        String payer = "";
        for (DormMember m : members) {
            if (m.getName() != null && s.contains(m.getName())) {
                payer = m.getName();
                break;
            }
        }

        // 剩下的部分去掉金额、人名和口头词，当作开支项目
        String name = s.replaceAll("\\d+(\\.\\d{1,2})?\\s*(元|块钱|块)?", " ");
        if (!payer.isEmpty()) {
            name = name.replace(payer, " ");
        }
        name = name.replaceAll("(买|购买|采购|记一笔|记账|一共|共|花了|垫付|付)", " ");
        name = name.replaceAll("[，,。.、：:!！?？\\s]+", " ").trim();
        if (name.isEmpty()) {
            name = "公共开销";
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("name", name);
        result.put("money", money);
        result.put("payer", payer);
        result.put("tip", payer.isEmpty() ? "没识别到付款人，请手动选择一下" : "已按名字识别到付款人：" + payer);
        return result;
    }
}