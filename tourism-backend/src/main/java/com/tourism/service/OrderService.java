package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.Order;

public interface OrderService extends IService<Order> {
    String create(Long userId, Long routeId, String travelDate, Integer peopleCount,
                  String contactName, String contactPhone);
    void cancel(Long orderId, Long userId);
    void updateStatus(Long orderId, String status);
}
