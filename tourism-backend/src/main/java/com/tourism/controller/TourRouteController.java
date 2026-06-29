package com.tourism.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.TourRoute;
import com.tourism.service.TourRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/route")
public class TourRouteController {

    @Autowired
    private TourRouteService tourRouteService;

    @GetMapping("/page")
    public Result<Page<TourRoute>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort) {
        return Result.ok(tourRouteService.frontPage(pageNum, pageSize, categoryId, minPrice, maxPrice, days, keyword, sort));
    }

    @GetMapping("/detail/{id}")
    public Result<TourRoute> detail(@PathVariable Long id) {
        return Result.ok(tourRouteService.getById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody TourRoute route) {
        tourRouteService.save(route);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody TourRoute route) {
        tourRouteService.updateById(route);
        return Result.ok();
    }

    @PutMapping("/status/{id}")
    public Result<?> status(@PathVariable Long id) {
        TourRoute route = tourRouteService.getById(id);
        route.setStatus(route.getStatus() == 1 ? 0 : 1);
        tourRouteService.updateById(route);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        tourRouteService.removeById(id);
        return Result.ok();
    }
}
