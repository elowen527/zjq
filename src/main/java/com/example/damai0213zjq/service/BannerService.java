package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.dto.BannerDTO;
import com.example.damai0213zjq.entity.Banner;

import java.util.List;

/**
 * 轮播图服务。
 */
public interface BannerService {

    List<Banner> listActive();

    PageResult<Banner> adminPage(int pageNum, int pageSize);

    void save(BannerDTO dto);

    void update(Long id, BannerDTO dto);

    void delete(Long id);
}
