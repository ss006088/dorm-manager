package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormNotice;
import com.dorm.service.DormNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
@CrossOrigin
public class NoticeController {

    @Autowired
    private DormNoticeService dormNoticeService;

    @GetMapping("/list")
    public Result<List<DormNotice>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormNoticeService.list(dormId));
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody DormNotice notice) {
        dormNoticeService.add(notice);
        return Result.success(null);
    }
}