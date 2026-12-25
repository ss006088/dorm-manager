package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormDuty;
import com.dorm.service.DormDutyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/duty")
@CrossOrigin
public class DutyController {

    @Autowired
    private DormDutyService dormDutyService;

    @GetMapping("/list")
    public Result<List<DormDuty>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormDutyService.list(dormId));
    }

    // 公平性统计：总班次、已完成、欠班、代班
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> stats(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormDutyService.stats(dormId));
    }

    // 自动排班，days 默认排 7 天
    @PostMapping("/plan")
    public Result<List<DormDuty>> plan(@RequestHeader("dormId") Integer dormId,
                                       @RequestParam(defaultValue = "7") Integer days) {
        return Result.success(dormDutyService.plan(dormId, days));
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody DormDuty duty) {
        dormDutyService.add(duty);
        return Result.success(null);
    }

    @PostMapping("/done/{id}")
    public Result<Object> done(@PathVariable Integer id) {
        dormDutyService.done(id);
        return Result.success(null);
    }

    // 换班 / 代班：请求体 {"id": 25, "toUser": "周八", "reason": "临时有事"}
    @PostMapping("/swap")
    public Result<DormDuty> swap(@RequestBody Map<String, Object> body) {
        Integer id = Integer.valueOf(String.valueOf(body.get("id")));
        String toUser = body.get("toUser") == null ? "" : String.valueOf(body.get("toUser"));
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        return Result.success(dormDutyService.swap(id, toUser, reason));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Integer id) {
        dormDutyService.remove(id);
        return Result.success(null);
    }
}