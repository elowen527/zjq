package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.entity.SysLog;

/**
 * 操作日志服务。
 */
public interface LogService {

    PageResult<SysLog> adminPage(int pageNum, int pageSize);
}
