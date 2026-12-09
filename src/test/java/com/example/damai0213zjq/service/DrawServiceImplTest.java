package com.example.damai0213zjq.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.example.damai0213zjq.common.LoginUser;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.BoxInfoMapper;
import com.example.damai0213zjq.mapper.BoxRecordMapper;
import com.example.damai0213zjq.service.impl.DrawServiceImpl;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 抽盒核心业务单元测试：覆盖正常抽盒与库存不足异常场景。
 */
@ExtendWith(MockitoExtension.class)
class DrawServiceImplTest {

    @Mock
    private BoxInfoMapper boxInfoMapper;

    @Mock
    private BoxRecordMapper boxRecordMapper;

    @Mock
    private RedisCache redisCache;

    @InjectMocks
    private DrawServiceImpl drawService;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, BoxInfo.class);
    }

    @BeforeEach
    void setUp() {
        UserContext.set(new LoginUser(1L, "user", "USER"));
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void drawShouldDecreaseStockAndCreateRecord() {
        BoxInfo box = buildBox(5);
        when(boxInfoMapper.selectById(1L)).thenReturn(box);
        when(boxInfoMapper.update(any(), any())).thenReturn(1);
        when(boxRecordMapper.insert(any(BoxRecord.class))).thenAnswer(invocation -> {
            BoxRecord record = invocation.getArgument(0);
            record.setId(100L);
            return 1;
        });

        BoxRecord record = drawService.draw(1L);

        assertNotNull(record.getId());
        assertEquals(1L, record.getUserId());
        assertEquals(1L, record.getBoxId());
        assertEquals("赛博机甲·霓虹突击", record.getBoxName());
        assertEquals(0, record.getStatus());
        verify(boxRecordMapper).insert(any(BoxRecord.class));
        verify(redisCache).deleteByPrefix("blindbox:box:");
    }

    @Test
    void drawShouldThrowWhenStockNotEnough() {
        BoxInfo box = buildBox(1);
        when(boxInfoMapper.selectById(1L)).thenReturn(box);
        when(boxInfoMapper.update(any(), any())).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class, () -> drawService.draw(1L));

        assertEquals("该盲盒库存不足", exception.getMessage());
        verify(boxRecordMapper, never()).insert(any(BoxRecord.class));
    }

    private BoxInfo buildBox(int stock) {
        BoxInfo box = new BoxInfo();
        box.setId(1L);
        box.setBoxName("赛博机甲·霓虹突击");
        box.setSeries("赛博朋克");
        box.setPrice(new BigDecimal("69.00"));
        box.setCoverImg("/images/box1.svg");
        box.setStock(stock);
        box.setStatus(1);
        return box;
    }
}
