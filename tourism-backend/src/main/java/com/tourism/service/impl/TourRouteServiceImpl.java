package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.TourRoute;
import com.tourism.mapper.TourRouteMapper;
import com.tourism.service.TourRouteService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TourRouteServiceImpl extends ServiceImpl<TourRouteMapper, TourRoute> implements TourRouteService {

    @Override
    public Page<TourRoute> frontPage(int pageNum, int pageSize, Long categoryId, Double minPrice,
                                      Double maxPrice, Integer days, String keyword, String sort) {
        LambdaQueryWrapper<TourRoute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TourRoute::getStatus, 1);

        if (categoryId != null) wrapper.eq(TourRoute::getCategoryId, categoryId);
        if (minPrice != null) wrapper.ge(TourRoute::getPrice, minPrice);
        if (maxPrice != null) wrapper.le(TourRoute::getPrice, maxPrice);
        if (days != null) wrapper.eq(TourRoute::getDays, days);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(TourRoute::getTitle, keyword)
                    .or().like(TourRoute::getDestination, keyword));
        }

        if ("price_asc".equals(sort)) wrapper.orderByAsc(TourRoute::getPrice);
        else if ("price_desc".equals(sort)) wrapper.orderByDesc(TourRoute::getPrice);
        else if ("sales".equals(sort)) wrapper.orderByDesc(TourRoute::getSales);
        else wrapper.orderByDesc(TourRoute::getCreateTime);

        return page(new Page<>(pageNum, pageSize), wrapper);
    }
}
