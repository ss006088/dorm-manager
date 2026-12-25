package com.dorm.service.impl;

import com.dorm.entity.DormDuty;
import com.dorm.entity.DormMember;
import com.dorm.mapper.DormDutyMapper;
import com.dorm.mapper.DormMemberMapper;
import com.dorm.service.DormDutyService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DormDutyServiceImpl implements DormDutyService {

    // 没填任务时的默认值，避免前端出现空白值日内容
    private static final String DEFAULT_TASKS = "扫地、拖地、倒垃圾";

    @Autowired
    private DormDutyMapper dormDutyMapper;

    @Autowired
    private DormMemberMapper dormMemberMapper;

    @Override
    public List<DormDuty> list(Integer dormId) {
        return dormDutyMapper.selectByDormId(dormId);
    }

    @Override
    public List<DormDuty> plan(Integer dormId, int days) {
        List<DormMember> members = dormMemberMapper.selectByDormId(dormId);
        if (members.isEmpty()) {
            throw new IllegalArgumentException("请先在成员页录入室友，再生成排班");
        }
        if (days <= 0) {
            days = 7;
        }
        List<DormDuty> history = dormDutyMapper.selectByDormId(dormId);

        // 先把每个人的历史数据算出来：谁被换出去过（欠班），谁已经做过（已完成）
        Map<String, Integer> owed = new HashMap<String, Integer>();
        Map<String, Integer> done = new HashMap<String, Integer>();
        for (DormMember m : members) {
            owed.put(m.getName(), 0);
            done.put(m.getName(), 0);
        }
        for (DormDuty d : history) {
            String origin = d.getOriginUser() == null ? d.getUserName() : d.getOriginUser();
            // 排班被换给别人，原始值日人算欠一个班，下次排班优先补上
            if (d.getOriginUser() != null && !d.getOriginUser().equals(d.getUserName())) {
                owed.merge(origin, 1, Integer::sum);
            }
            if (d.getStatus() != null && d.getStatus() == 1) {
                done.merge(d.getUserName(), 1, Integer::sum);
            }
        }

        // 排序规则：欠班多的先排，欠班一样则做得少的先排，保证长期公平
        List<DormMember> queue = new ArrayList<DormMember>(members);
        queue.sort((a, b) -> {
            int oa = owed.getOrDefault(a.getName(), 0);
            int ob = owed.getOrDefault(b.getName(), 0);
            if (oa != ob) {
                return ob - oa;
            }
            int da = done.getOrDefault(a.getName(), 0);
            int db = done.getOrDefault(b.getName(), 0);
            return da - db;
        });

        // 已经排过班的日期不能再排，否则一天出现两个人值日
        Set<String> used = new HashSet<String>();
        for (DormDuty d : history) {
            if (d.getDutyDate() != null) {
                used.add(d.getDutyDate());
            }
        }

        List<DormDuty> created = new ArrayList<DormDuty>();
        int offset = 0;
        int guard = 0;
        // guard 防止日期全被占满时死循环
        while (created.size() < days && guard < days * 5 + 30) {
            guard++;
            String date = DateTimeUtil.plusDays(offset++);
            if (used.contains(date)) {
                continue;
            }
            // 只排今天及以后，历史日期不补排
            if (LocalDate.parse(date).isBefore(LocalDate.now())) {
                continue;
            }
            DormMember pick = queue.get(created.size() % queue.size());
            created.add(buildDuty(dormId, date, pick.getName(), DEFAULT_TASKS));
            used.add(date);
        }

        if (created.isEmpty()) {
            return created;
        }
        dormDutyMapper.batchInsert(created);

        // 回查一次拿到自增 id，前端可以直接拿去点"完成"
        Set<String> newDates = new HashSet<String>();
        for (DormDuty d : created) {
            newDates.add(d.getDutyDate());
        }
        List<DormDuty> saved = new ArrayList<DormDuty>();
        for (DormDuty row : dormDutyMapper.selectByDormId(dormId)) {
            if (newDates.contains(row.getDutyDate())) {
                saved.add(row);
            }
        }
        return saved;
    }

    @Override
    public void add(DormDuty duty) {
        if (duty.getDutyDate() == null || duty.getDutyDate().trim().isEmpty()) {
            throw new IllegalArgumentException("请选择值日日期");
        }
        if (duty.getUserName() == null || duty.getUserName().trim().isEmpty()) {
            throw new IllegalArgumentException("请填写值日人");
        }
        DormDuty exist = dormDutyMapper.selectByDate(duty.getDormId(), duty.getDutyDate());
        if (exist != null) {
            throw new IllegalArgumentException("该日期已有排班，如需调整请用换班功能，或先删除原排班");
        }
        String tasks = duty.getTasks() != null && !duty.getTasks().trim().isEmpty() ? duty.getTasks() : DEFAULT_TASKS;
        dormDutyMapper.insert(buildDuty(duty.getDormId(), duty.getDutyDate(), duty.getUserName(), tasks));
    }

    @Override
    public void done(Integer id) {
        DormDuty duty = dormDutyMapper.selectById(id);
        if (duty == null) {
            throw new IllegalArgumentException("排班不存在");
        }
        // 重复点完成不报错，直接忽略，避免前端连点
        if (duty.getStatus() == null || duty.getStatus() != 1) {
            dormDutyMapper.updateStatus(id, 1, DateTimeUtil.now());
        }
    }

    @Override
    public DormDuty swap(Integer id, String toUser, String reason) {
        DormDuty duty = dormDutyMapper.selectById(id);
        if (duty == null) {
            throw new IllegalArgumentException("排班不存在");
        }
        if (duty.getStatus() != null && duty.getStatus() == 1) {
            throw new IllegalArgumentException("这次值日已完成，不能再换班");
        }
        if (toUser == null || toUser.trim().isEmpty()) {
            throw new IllegalArgumentException("请选择代班的室友");
        }
        String target = toUser.trim();
        if (target.equals(duty.getUserName())) {
            throw new IllegalArgumentException("代班人不能是原值日人本人");
        }
        // 代班人必须是本宿舍在册成员，防止前端传脏数据
        boolean isMember = false;
        for (DormMember m : dormMemberMapper.selectByDormId(duty.getDormId())) {
            if (target.equals(m.getName())) {
                isMember = true;
                break;
            }
        }
        if (!isMember) {
            throw new IllegalArgumentException("代班人必须是本宿舍在册成员");
        }
        DormDuty sameDay = dormDutyMapper.selectByDate(duty.getDormId(), duty.getDutyDate());
        if (sameDay != null && !sameDay.getId().equals(duty.getId())) {
            throw new IllegalArgumentException("该日期已有其他排班，无法换班");
        }

        // 原始值日人只记第一次换班前的人，后面再换班也不会被覆盖，还班才有依据
        String origin = duty.getOriginUser() == null ? duty.getUserName() : duty.getOriginUser();
        String why = reason != null && !reason.trim().isEmpty() ? reason.trim() : "临时有事";
        String note = why + "（" + DateTimeUtil.now() + " 由 " + duty.getUserName() + " 换给 " + target + "）";

        DormDuty update = new DormDuty();
        update.setId(duty.getId());
        update.setUserName(target);
        update.setOriginUser(origin);
        update.setSwapReason(note);
        dormDutyMapper.updateSwap(update);
        return dormDutyMapper.selectById(id);
    }

    @Override
    public void remove(Integer id) {
        dormDutyMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> stats(Integer dormId) {
        List<DormMember> members = dormMemberMapper.selectByDormId(dormId);
        List<DormDuty> duties = dormDutyMapper.selectByDormId(dormId);
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (DormMember m : members) {
            int total = 0;
            int done = 0;
            int owed = 0;
            int helped = 0;
            for (DormDuty d : duties) {
                String origin = d.getOriginUser() == null ? d.getUserName() : d.getOriginUser();
                boolean swapped = d.getOriginUser() != null && !d.getOriginUser().equals(d.getUserName());
                // 原始值日人：计入总班次，被换出去的那次算欠班
                if (m.getName().equals(origin)) {
                    total++;
                    if (swapped) {
                        owed++;
                    }
                    if (d.getStatus() != null && d.getStatus() == 1) {
                        done++;
                    }
                }
                // 代班人：帮别人做的次数
                if (swapped && m.getName().equals(d.getUserName())) {
                    helped++;
                }
            }
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("name", m.getName());
            row.put("bedNo", m.getBedNo());
            row.put("total", total);
            row.put("done", done);
            row.put("owed", owed);
            row.put("helped", helped);
            result.add(row);
        }
        return result;
    }

    private DormDuty buildDuty(Integer dormId, String date, String userName, String tasks) {
        DormDuty d = new DormDuty();
        d.setDormId(dormId);
        d.setDutyDate(date);
        d.setUserName(userName);
        // 新建时原始值日人就是本人，换班后才会有差异
        d.setOriginUser(userName);
        d.setTasks(tasks);
        d.setStatus(0);
        return d;
    }
}