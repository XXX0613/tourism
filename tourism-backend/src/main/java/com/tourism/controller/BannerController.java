package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.Banner;
import com.tourism.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.list(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1).orderByAsc(Banner::getSort)));
    }

    @GetMapping("/page")
    public Result<Page<Banner>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(bannerService.page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort)));
    }

    @PostMapping
    public Result<?> add(@RequestBody Banner banner) { bannerService.save(banner); return Result.ok(); }

    @PutMapping
    public Result<?> update(@RequestBody Banner banner) { bannerService.updateById(banner); return Result.ok(); }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) { bannerService.removeById(id); return Result.ok(); }
}
