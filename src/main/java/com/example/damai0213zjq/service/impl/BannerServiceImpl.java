package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.dto.BannerDTO;
import com.example.damai0213zjq.entity.Banner;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.BannerMapper;
import com.example.damai0213zjq.service.BannerService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 轮播图服务实现，启用列表使用 Redis 缓存。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private static final String CACHE_KEY = "blindbox:banner:list";
    private static final TypeReference<List<Banner>> LIST_TYPE = new TypeReference<>() {
    };

    private final BannerMapper bannerMapper;
    private final RedisCache redisCache;

    @Override
    public List<Banner> listActive() {
        List<Banner> cached = redisCache.get(CACHE_KEY, LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        List<Banner> list = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSort)
                .orderByDesc(Banner::getCreateTime));
        redisCache.set(CACHE_KEY, list, 600);
        return list;
    }

    @Override
    public PageResult<Banner> adminPage(int pageNum, int pageSize) {
        Page<Banner> page = bannerMapper.selectPage(new Page<>(normalizePage(pageNum), normalizeSize(pageSize)),
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort).orderByDesc(Banner::getCreateTime));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public void save(BannerDTO dto) {
        Banner banner = new Banner();
        fill(banner, dto);
        banner.setCreateTime(LocalDateTime.now());
        bannerMapper.insert(banner);
        clearCache();
        log.info("新增轮播图：{}", banner.getTitle());
    }

    @Override
    public void update(Long id, BannerDTO dto) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        fill(banner, dto);
        bannerMapper.updateById(banner);
        clearCache();
        log.info("修改轮播图：{}", banner.getTitle());
    }

    @Override
    public void delete(Long id) {
        if (bannerMapper.selectById(id) == null) {
            throw new BusinessException("轮播图不存在");
        }
        bannerMapper.deleteById(id);
        clearCache();
        log.info("删除轮播图：{}", id);
    }

    private void fill(Banner banner, BannerDTO dto) {
        banner.setTitle(dto.getTitle());
        banner.setImageUrl(dto.getImageUrl());
        banner.setSort(dto.getSort() == null ? 0 : dto.getSort());
        banner.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
    }

    private void clearCache() {
        redisCache.deleteByPrefix("blindbox:banner:");
    }

    private long normalizePage(int pageNum) {
        return pageNum < 1 ? 1 : pageNum;
    }

    private long normalizeSize(int pageSize) {
        if (pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
