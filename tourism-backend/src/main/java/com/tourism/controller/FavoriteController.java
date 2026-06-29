package com.tourism.controller;

import com.tourism.common.Result;
import com.tourism.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/{routeId}")
    public Result<?> favorite(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.favorite(userId, routeId);
        return Result.ok();
    }

    @DeleteMapping("/{routeId}")
    public Result<?> unfavorite(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.unfavorite(userId, routeId);
        return Result.ok();
    }

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(favoriteService.myFavorites(userId));
    }

    @GetMapping("/check/{routeId}")
    public Result<Boolean> check(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(favoriteService.isFavorited(userId, routeId));
    }
}
