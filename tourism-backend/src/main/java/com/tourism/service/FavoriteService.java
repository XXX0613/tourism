package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.Favorite;
import java.util.List;

public interface FavoriteService extends IService<Favorite> {
    void favorite(Long userId, Long routeId);
    void unfavorite(Long userId, Long routeId);
    List<Favorite> myFavorites(Long userId);
    boolean isFavorited(Long userId, Long routeId);
}
