package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.dto.ShipDTO;
import com.example.damai0213zjq.entity.UserOrder;

/**
 * 订单服务。
 */
public interface OrderService {

    UserOrder shipRecords(ShipDTO dto);

    PageResult<UserOrder> myOrders(int pageNum, int pageSize);

    void confirm(Long orderId);

    PageResult<UserOrder> adminPage(int pageNum, int pageSize, Integer status, String orderNo);

    void adminShip(Long orderId);
}
