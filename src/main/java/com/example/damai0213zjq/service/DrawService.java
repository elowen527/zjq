package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.entity.BoxRecord;

/**
 * 抽盒服务。
 */
public interface DrawService {

    BoxRecord draw(Long boxId);

    PageResult<BoxRecord> myRecords(int pageNum, int pageSize, Integer status);

    PageResult<BoxRecord> adminPage(int pageNum, int pageSize);
}
