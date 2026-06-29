package com.tourism.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.Order;
import com.tourism.entity.TourRoute;
import com.tourism.mapper.OrderMapper;
import com.tourism.service.OrderService;
import com.tourism.service.TourRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private TourRouteService tourRouteService;

    @Override
    public String create(Long userId, Long routeId, String travelDate, Integer peopleCount,
                          String contactName, String contactPhone) {
        TourRoute route = tourRouteService.getById(routeId);
        if (route == null || route.getStatus() == 0) {
            throw new RuntimeException("线路不存在或已下架");
        }

        String orderNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int)(Math.random() * 10000));

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setRouteId(routeId);
        order.setRouteTitle(route.getTitle());
        order.setTravelDate(LocalDate.parse(travelDate));
        order.setPeopleCount(peopleCount);
        order.setTotalPrice(route.getPrice().multiply(new BigDecimal(peopleCount)));
        order.setContactName(contactName);
        order.setContactPhone(contactPhone);
        order.setStatus("pending");
        save(order);

        route.setSales(route.getSales() + 1);
        tourRouteService.updateById(route);

        return orderNo;
    }

    @Override
    public void cancel(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("只能取消待支付订单");
        }
        order.setStatus("cancelled");
        updateById(order);
    }

    @Override
    public void updateStatus(Long orderId, String status) {
        Order order = getById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(status);
        updateById(order);
    }
}
