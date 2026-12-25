package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormRepair;
import com.dorm.service.DormRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
@CrossOrigin
public class RepairController {

    @Autowired
    private DormRepairService dormRepairService;

    @GetMapping("/list")
    public Result<List<DormRepair>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormRepairService.list(dormId));
    }

    // 报修提交后直接返回带受理方和时限的单子，页面不用再查一次
    @PostMapping("/add")
    public Result<DormRepair> add(@RequestBody DormRepair repair) {
        return Result.success(dormRepairService.add(repair));
    }

    // 受理/完工：请求体 {"id": 3, "status": 1, "handler": "电工班 刘师傅"}
    @PostMapping("/handle")
    public Result<Object> handle(@RequestBody Map<String, Object> body) {
        Integer id = Integer.valueOf(String.valueOf(body.get("id")));
        Integer status = Integer.valueOf(String.valueOf(body.get("status")));
        String handler = body.get("handler") == null ? "" : String.valueOf(body.get("handler"));
        dormRepairService.handle(id, status, handler);
        return Result.success(null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Integer id) {
        dormRepairService.remove(id);
        return Result.success(null);
    }
}