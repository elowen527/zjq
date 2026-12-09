package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.BoxInfoMapper;
import com.example.damai0213zjq.mapper.BoxRecordMapper;
import com.example.damai0213zjq.service.DrawService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 抽盒服务实现：条件扣减库存，保证并发下不超卖。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DrawServiceImpl implements DrawService {

    private final BoxInfoMapper boxInfoMapper;
    private final BoxRecordMapper boxRecordMapper;
    private final RedisCache redisCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BoxRecord draw(Long boxId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录后再抽盒");
        }
        BoxInfo box = boxInfoMapper.selectById(boxId);
        if (box == null || box.getStatus() == null || box.getStatus() != 1) {
            throw new BusinessException("盲盒不存在或已下架");
        }
        if (box.getStock() == null || box.getStock() <= 0) {
            throw new BusinessException("该盲盒库存不足");
        }

        LambdaUpdateWrapper<BoxInfo> updateWrapper = new LambdaUpdateWrapper<BoxInfo>()
                .eq(BoxInfo::getId, boxId)
                .gt(BoxInfo::getStock, 0)
                .setSql("stock = stock - 1")
                .set(BoxInfo::getUpdateTime, LocalDateTime.now());
        int rows = boxInfoMapper.update(null, updateWrapper);
        if (rows == 0) {
            throw new BusinessException("该盲盒库存不足");
        }

        BoxRecord record = new BoxRecord();
        record.setUserId(userId);
        record.setBoxId(box.getId());
        record.setBoxName(box.getBoxName());
        record.setCoverImg(box.getCoverImg());
        record.setPrice(box.getPrice());
        record.setStatus(0);
        record.setDrawTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        boxRecordMapper.insert(record);

        redisCache.deleteByPrefix("blindbox:box:");
        log.info("用户 {} 抽取盲盒 {}，记录 ID：{}", userId, box.getBoxName(), record.getId());
        return record;
    }

    @Override
    public PageResult<BoxRecord> myRecords(int pageNum, int pageSize, Integer status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        LambdaQueryWrapper<BoxRecord> wrapper = new LambdaQueryWrapper<BoxRecord>()
                .eq(BoxRecord::getUserId, userId)
                .eq(status != null, BoxRecord::getStatus, status)
                .orderByDesc(BoxRecord::getDrawTime);
        Page<BoxRecord> page = boxRecordMapper.selectPage(new Page<>(pageNum < 1 ? 1 : pageNum,
                pageSize < 1 ? 10 : Math.min(pageSize, 100)), wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public PageResult<BoxRecord> adminPage(int pageNum, int pageSize) {
        Page<BoxRecord> page = boxRecordMapper.selectPage(new Page<>(pageNum < 1 ? 1 : pageNum,
                pageSize < 1 ? 10 : Math.min(pageSize, 100)),
                new LambdaQueryWrapper<BoxRecord>().orderByDesc(BoxRecord::getDrawTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }
}
