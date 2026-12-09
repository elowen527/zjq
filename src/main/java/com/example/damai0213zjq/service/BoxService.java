package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.dto.BoxDTO;
import com.example.damai0213zjq.entity.BoxInfo;

/**
 * 盲盒商品服务。
 */
public interface BoxService {

    PageResult<BoxInfo> publicPage(int pageNum, int pageSize, String keyword, String series);

    BoxInfo detail(Long id);

    PageResult<BoxInfo> adminPage(int pageNum, int pageSize, String keyword, String series, Integer status);

    void save(BoxDTO dto);

    void update(Long id, BoxDTO dto);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
