package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.Favorite;
import com.tourism.mapper.FavoriteMapper;
import com.tourism.service.FavoriteService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    public void favorite(Long userId, Long routeId) {
        if (isFavorited(userId, routeId)) return;
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setRouteId(routeId);
        save(f);
    }

    public void unfavorite(Long userId, Long routeId) {
        remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getRouteId, routeId));
    }

    public List<Favorite> myFavorites(Long userId) {
        return list(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
    }

    public boolean isFavorited(Long userId, Long routeId) {
        return count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getRouteId, routeId)) > 0;
    }
}
