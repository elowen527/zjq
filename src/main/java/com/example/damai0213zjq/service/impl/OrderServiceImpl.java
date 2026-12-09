package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.dto.ShipDTO;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.entity.UserOrder;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.BoxRecordMapper;
import com.example.damai0213zjq.mapper.UserOrderMapper;
import com.example.damai0213zjq.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BoxRecordMapper boxRecordMapper;
    private final UserOrderMapper userOrderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserOrder shipRecords(ShipDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        List<BoxRecord> records = boxRecordMapper.selectBatchIds(dto.getRecordIds());
        if (records.size() != dto.getRecordIds().size()) {
            throw new BusinessException("部分盒柜记录不存在");
        }
        for (BoxRecord record : records) {
            if (!userId.equals(record.getUserId())) {
                throw new BusinessException("不能操作他人的盒柜记录");
            }
            if (record.getStatus() == null || record.getStatus() != 0) {
                throw new BusinessException("记录【" + record.getBoxName() + "】已申请发货，请勿重复提交");
            }
        }

        BigDecimal total = records.stream()
                .map(BoxRecord::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        UserOrder order = new UserOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(0);
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setCreateTime(LocalDateTime.now());
        userOrderMapper.insert(order);

        LambdaUpdateWrapper<BoxRecord> updateWrapper = new LambdaUpdateWrapper<BoxRecord>()
                .in(BoxRecord::getId, dto.getRecordIds())
                .eq(BoxRecord::getUserId, userId)
                .eq(BoxRecord::getStatus, 0)
                .set(BoxRecord::getOrderId, order.getId())
                .set(BoxRecord::getStatus, 1);
        boxRecordMapper.update(null, updateWrapper);

        log.info("用户 {} 申请发货，订单号：{}，金额：{}", userId, order.getOrderNo(), total);
        return order;
    }

    @Override
    public PageResult<UserOrder> myOrders(int pageNum, int pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        Page<UserOrder> page = userOrderMapper.selectPage(new Page<>(normalizePage(pageNum), normalizeSize(pageSize)),
                new LambdaQueryWrapper<UserOrder>()
                        .eq(UserOrder::getUserId, userId)
                        .orderByDesc(UserOrder::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public void confirm(Long orderId) {
        Long userId = UserContext.getUserId();
        UserOrder order = userOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "不能操作他人的订单");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不允许确认收货");
        }
        order.setStatus(2);
        order.setFinishTime(LocalDateTime.now());
        userOrderMapper.updateById(order);
        log.info("用户 {} 确认收货，订单号：{}", userId, order.getOrderNo());
    }

    @Override
    public PageResult<UserOrder> adminPage(int pageNum, int pageSize, Integer status, String orderNo) {
        Page<UserOrder> page = userOrderMapper.selectPage(new Page<>(normalizePage(pageNum), normalizeSize(pageSize)),
                new LambdaQueryWrapper<UserOrder>()
                        .eq(status != null, UserOrder::getStatus, status)
                        .like(orderNo != null && !orderNo.isBlank(), UserOrder::getOrderNo, orderNo)
                        .orderByDesc(UserOrder::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminShip(Long orderId) {
        UserOrder order = userOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 0) {
            throw new BusinessException("当前订单状态不允许发货");
        }
        order.setStatus(1);
        order.setShipTime(LocalDateTime.now());
        userOrderMapper.updateById(order);

        boxRecordMapper.update(null, new LambdaUpdateWrapper<BoxRecord>()
                .eq(BoxRecord::getOrderId, orderId)
                .set(BoxRecord::getStatus, 2));
        log.info("管理员发货，订单号：{}", order.getOrderNo());
    }

    private String generateOrderNo() {
        return "BB" + LocalDateTime.now().format(ORDER_NO_FORMATTER)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private int normalizePage(int pageNum) {
        return pageNum < 1 ? 1 : pageNum;
    }

    private int normalizeSize(int pageSize) {
        if (pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
