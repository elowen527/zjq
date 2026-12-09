package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.dto.BoxDTO;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.BoxInfoMapper;
import com.example.damai0213zjq.service.BoxService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 盲盒服务实现，前台分页使用 Redis 缓存。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BoxServiceImpl implements BoxService {

    private final BoxInfoMapper boxInfoMapper;
    private final RedisCache redisCache;

    @Override
    public PageResult<BoxInfo> publicPage(int pageNum, int pageSize, String keyword, String series) {
        int page = normalizePage(pageNum);
        int size = normalizeSize(pageSize);
        String kw = keyword == null ? "" : keyword.trim();
        String sr = series == null ? "" : series.trim();
        String cacheKey = "blindbox:box:page:" + page + ":" + size + ":" + kw + ":" + sr;
        PageResult<BoxInfo> cached = redisCache.get(cacheKey, new TypeReference<PageResult<BoxInfo>>() {
        });
        if (cached != null) {
            return cached;
        }
        LambdaQueryWrapper<BoxInfo> wrapper = new LambdaQueryWrapper<BoxInfo>()
                .eq(BoxInfo::getStatus, 1)
                .like(kw.length() > 0, BoxInfo::getBoxName, kw)
                .eq(sr.length() > 0, BoxInfo::getSeries, sr)
                .orderByDesc(BoxInfo::getCreateTime);
        Page<BoxInfo> result = boxInfoMapper.selectPage(new Page<>(page, size), wrapper);
        PageResult<BoxInfo> pageResult = new PageResult<>(result.getTotal(), result.getRecords());
        redisCache.set(cacheKey, pageResult, 300);
        return pageResult;
    }

    @Override
    public BoxInfo detail(Long id) {
        BoxInfo box = boxInfoMapper.selectById(id);
        if (box == null || box.getStatus() == null || box.getStatus() != 1) {
            throw new BusinessException("盲盒不存在或已下架");
        }
        return box;
    }

    @Override
    public PageResult<BoxInfo> adminPage(int pageNum, int pageSize, String keyword, String series, Integer status) {
        LambdaQueryWrapper<BoxInfo> wrapper = new LambdaQueryWrapper<BoxInfo>()
                .like(keyword != null && !keyword.isBlank(), BoxInfo::getBoxName, keyword)
                .eq(series != null && !series.isBlank(), BoxInfo::getSeries, series)
                .eq(status != null, BoxInfo::getStatus, status)
                .orderByDesc(BoxInfo::getCreateTime);
        Page<BoxInfo> result = boxInfoMapper.selectPage(new Page<>(normalizePage(pageNum), normalizeSize(pageSize)), wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public void save(BoxDTO dto) {
        BoxInfo box = new BoxInfo();
        fill(box, dto);
        box.setCreateTime(LocalDateTime.now());
        box.setUpdateTime(LocalDateTime.now());
        boxInfoMapper.insert(box);
        clearCache();
        log.info("新增盲盒：{}，库存：{}", box.getBoxName(), box.getStock());
    }

    @Override
    public void update(Long id, BoxDTO dto) {
        BoxInfo box = boxInfoMapper.selectById(id);
        if (box == null) {
            throw new BusinessException("盲盒不存在");
        }
        fill(box, dto);
        box.setUpdateTime(LocalDateTime.now());
        boxInfoMapper.updateById(box);
        clearCache();
        log.info("修改盲盒：{}", box.getBoxName());
    }

    @Override
    public void delete(Long id) {
        if (boxInfoMapper.selectById(id) == null) {
            throw new BusinessException("盲盒不存在");
        }
        boxInfoMapper.deleteById(id);
        clearCache();
        log.info("删除盲盒：{}", id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        BoxInfo box = boxInfoMapper.selectById(id);
        if (box == null) {
            throw new BusinessException("盲盒不存在");
        }
        box.setStatus(status);
        box.setUpdateTime(LocalDateTime.now());
        boxInfoMapper.updateById(box);
        clearCache();
        log.info("盲盒 {} 状态更新为：{}", id, status);
    }

    private void fill(BoxInfo box, BoxDTO dto) {
        box.setBoxName(dto.getBoxName());
        box.setSeries(dto.getSeries());
        box.setPrice(dto.getPrice());
        box.setCoverImg(dto.getCoverImg());
        box.setStock(dto.getStock());
        box.setDescription(dto.getDescription());
        box.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
    }

    private void clearCache() {
        redisCache.deleteByPrefix("blindbox:box:");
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
