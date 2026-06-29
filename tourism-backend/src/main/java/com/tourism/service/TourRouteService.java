package com.tourism.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.TourRoute;

public interface TourRouteService extends IService<TourRoute> {
    Page<TourRoute> frontPage(int pageNum, int pageSize, Long categoryId, Double minPrice,
                               Double maxPrice, Integer days, String keyword, String sort);
}
