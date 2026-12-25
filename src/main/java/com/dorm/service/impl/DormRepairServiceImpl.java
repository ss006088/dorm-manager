package com.dorm.service.impl;

import com.dorm.entity.DormRepair;
import com.dorm.mapper.DormRepairMapper;
import com.dorm.service.DormRepairService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DormRepairServiceImpl implements DormRepairService {

    @Autowired
    private DormRepairMapper dormRepairMapper;

    @Override
    public List<DormRepair> list(Integer dormId) {
        return dormRepairMapper.selectByDormId(dormId);
    }

    @Override
    public DormRepair add(DormRepair repair) {
        if (repair.getTitle() == null || repair.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("报修标题不能为空");
        }
        if (repair.getDormId() == null) {
            throw new IllegalArgumentException("缺少宿舍编号");
        }
        if (repair.getType() == null || repair.getType().trim().isEmpty()) {
            repair.setType("其他");
        }
        // 按故障类型直接分派受理方，并算出承诺响应时间，宿舍这边不用自己判断该找谁
        repair.setAssignee(assigneeOf(repair.getType()));
        repair.setExpectTime(DateTimeUtil.plusHours(expectHoursOf(repair.getType())));
        repair.setSubmitTime(DateTimeUtil.now());
        repair.setStatus(0);
        repair.setHandler(null);
        if (repair.getContent() == null || repair.getContent().trim().isEmpty()) {
            repair.setContent(repair.getTitle());
        }
        dormRepairMapper.insert(repair);
        return repair;
    }

    @Override
    public void handle(Integer id, Integer status, String handler) {
        DormRepair repair = dormRepairMapper.selectById(id);
        if (repair == null) {
            throw new IllegalArgumentException("报修单不存在");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new IllegalArgumentException("状态只能是 1（处理中）或 2（已完工）");
        }
        String who = handler == null ? "" : handler.trim();
        if (who.isEmpty() && status == 1) {
            // 受理时没填具体师傅，先记成后勤值班师傅
            who = "后勤值班师傅";
        }
        if (who.isEmpty()) {
            who = repair.getHandler();
        }
        if (status == 2 && (who == null || who.isEmpty())) {
            throw new IllegalArgumentException("完工前请填写实际处理人");
        }
        dormRepairMapper.updateStatus(id, status, who);
    }

    @Override
    public void remove(Integer id) {
        dormRepairMapper.deleteById(id);
    }

    // 报修该报给谁：按故障类型映射到校内实际的受理单位
    private String assigneeOf(String type) {
        switch (type) {
            case "水电":
                return "后勤水电班（宿管登记）";
            case "电器":
                return "后勤电工班";
            case "门窗":
                return "后勤维修班（宿管登记）";
            case "家具":
                return "后勤维修班";
            case "网络":
                return "校园网服务中心";
            default:
                return "宿管值班室";
        }
    }

    // 承诺响应时限（小时），越影响生活的越短
    private int expectHoursOf(String type) {
        switch (type) {
            case "水电":
                return 2;
            case "电器":
                return 4;
            case "网络":
                return 12;
            case "门窗":
                return 24;
            case "家具":
                return 48;
            default:
                return 24;
        }
    }
}