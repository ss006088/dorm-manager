package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormGoods;
import com.dorm.service.DormGoodsService;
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
@RequestMapping("/api/goods")
@CrossOrigin
public class GoodsController {

    @Autowired
    private DormGoodsService dormGoodsService;

    @GetMapping("/list")
    public Result<List<DormGoods>> list(@RequestHeader("dormId") Integer dormId) {
        return Result.success(dormGoodsService.list(dormId));
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody DormGoods goods) {
        dormGoodsService.add(goods);
        return Result.success(null);
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody DormGoods goods) {
        dormGoodsService.update(goods);
        return Result.success(null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Integer id) {
        dormGoodsService.remove(id);
        return Result.success(null);
    }
}