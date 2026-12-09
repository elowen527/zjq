package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.entity.SysLog;
import com.example.damai0213zjq.mapper.SysLogMapper;
import com.example.damai0213zjq.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现。
 */
@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final SysLogMapper sysLogMapper;

    @Override
    public PageResult<SysLog> adminPage(int pageNum, int pageSize) {
        Page<SysLog> page = sysLogMapper.selectPage(
                new Page<>(pageNum < 1 ? 1 : pageNum, pageSize < 1 ? 10 : Math.min(pageSize, 100)),
                new LambdaQueryWrapper<SysLog>().orderByDesc(SysLog::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }
}
