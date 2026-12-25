package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormInfo;
import com.dorm.service.DormInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
@CrossOrigin
public class InfoController {

    @Autowired
    private DormInfoService dormInfoService;

    // 宿舍名称与人数上限
    @GetMapping
    public Result<DormInfo> get(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormInfoService.getById(dormId));
    }
}