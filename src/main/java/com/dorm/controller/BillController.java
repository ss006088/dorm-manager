package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormBill;
import com.dorm.service.DormBillService;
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
@RequestMapping("/api/bill")
@CrossOrigin
public class BillController {

    @Autowired
    private DormBillService dormBillService;

    @GetMapping("/list")
    public Result<List<DormBill>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormBillService.list(dormId));
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody DormBill bill) {
        dormBillService.add(bill);
        return Result.success(null);
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody DormBill bill) {
        dormBillService.update(bill);
        return Result.success(null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Integer id) {
        dormBillService.remove(id);
        return Result.success(null);
    }

    // AA 结算方案
    @GetMapping("/settlement")
    public Result<Map<String, Object>> settlement(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormBillService.settlement(dormId));
    }

    // 一句话记账：请求体 {"text": "买抽纸 18 元 王五付"}
    @PostMapping("/parse")
    public Result<Map<String, Object>> parse(@RequestBody Map<String, String> body, @RequestHeader("dormId") Integer dormId) {
        return Result.success(dormBillService.parseText(body.get("text"), dormId));
    }
}