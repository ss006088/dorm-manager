package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormMember;
import com.dorm.service.DormMemberService;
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

@RestController
@RequestMapping("/api/member")
@CrossOrigin
public class MemberController {

    @Autowired
    private DormMemberService dormMemberService;

    @GetMapping("/list")
    public Result<List<DormMember>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormMemberService.list(dormId));
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody DormMember member) {
        dormMemberService.add(member);
        return Result.success(null);
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody DormMember member) {
        dormMemberService.update(member);
        return Result.success(null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Integer id) {
        dormMemberService.remove(id);
        return Result.success(null);
    }
}