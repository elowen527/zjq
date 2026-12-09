package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.entity.UserOrder;
import com.example.damai0213zjq.mapper.BoxInfoMapper;
import com.example.damai0213zjq.mapper.BoxRecordMapper;
import com.example.damai0213zjq.mapper.UserMapper;
import com.example.damai0213zjq.mapper.UserOrderMapper;
import com.example.damai0213zjq.service.StatsService;
import com.example.damai0213zjq.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 看板统计服务实现。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final UserMapper userMapper;
    private final BoxInfoMapper boxInfoMapper;
    private final BoxRecordMapper boxRecordMapper;
    private final UserOrderMapper userOrderMapper;

    @Override
    public StatsVO stats() {
        long userCount = userMapper.selectCount(null);
        long boxCount = boxInfoMapper.selectCount(null);
        long todayDrawCount = boxRecordMapper.selectCount(new LambdaQueryWrapper<BoxRecord>()
                .ge(BoxRecord::getDrawTime, LocalDate.now().atStartOfDay()));
        long pendingOrderCount = userOrderMapper.selectCount(new LambdaQueryWrapper<UserOrder>()
                .eq(UserOrder::getStatus, 0));
        return new StatsVO(userCount, boxCount, todayDrawCount, pendingOrderCount);
    }
}
