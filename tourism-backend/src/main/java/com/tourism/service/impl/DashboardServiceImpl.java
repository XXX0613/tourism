package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.entity.Order;
import com.tourism.entity.TourRoute;
import com.tourism.service.DashboardService;
import com.tourism.service.OrderService;
import com.tourism.service.TourRouteService;
import com.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired private UserService userService;
    @Autowired private TourRouteService tourRouteService;
    @Autowired private OrderService orderService;

    @Override
    public Map<String, Object> stats() {
        Map<String, Object> map = new HashMap<>();
        map.put("userCount", userService.count());
        map.put("routeCount", tourRouteService.count());
        map.put("orderCount", orderService.count());

        List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>().eq(Order::getStatus, "paid"));
        BigDecimal total = orders.stream().map(Order::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("totalAmount", total);
        return map;
    }

    @Override
    public List<Map<String, Object>> trend() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(29);
        List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, start).le(Order::getCreateTime, end.plusDays(1)));

        Map<LocalDate, Long> dayCount = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getCreateTime().toLocalDate(), Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", d.toString());
            item.put("count", dayCount.getOrDefault(d, 0L));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<TourRoute> hotRoutes() {
        return tourRouteService.list(new LambdaQueryWrapper<TourRoute>()
                .eq(TourRoute::getStatus, 1).orderByDesc(TourRoute::getSales).last("LIMIT 10"));
    }
}
