package com.creator.service;

import com.creator.mapper.CreatorMapper;
import com.creator.mapper.UserMapper;
import com.creator.mapper.WorkMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private CreatorMapper creatorMapper;

    @Mock
    private WorkMapper workMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private TipService tipService;

    @Mock
    private PurchaseService purchaseService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void adminDashboardShouldUseRealUserCount() {
        when(userMapper.countAll(null, null)).thenReturn(20L);
        when(creatorMapper.countAll(null, 1, null)).thenReturn(5L);
        when(creatorMapper.countAll(null, 0, null)).thenReturn(2L);
        when(workMapper.countAll(null, null, null, 1)).thenReturn(12L);
        when(workMapper.countAll(null, null, 1, 1)).thenReturn(4L);
        when(creatorMapper.findPopular(5)).thenReturn(Collections.emptyList());
        when(workMapper.findPopular(5)).thenReturn(Collections.emptyList());

        Map<String, Object> result = dashboardService.adminDashboard();

        assertEquals(20L, result.get("totalUsers"));
        assertEquals(5L, result.get("totalCreators"));
        assertEquals(2L, result.get("pendingCreators"));
        assertEquals(12L, result.get("totalWorks"));
        assertEquals(4L, result.get("paidWorks"));
    }

    @Test
    void creatorDashboardShouldAggregateIncomeSources() {
        when(creatorMapper.findById(8L)).thenReturn(new com.creator.entity.Creator());
        when(tipService.sumByCreatorId(8L)).thenReturn(new BigDecimal("10.00"));
        when(purchaseService.sumByCreatorId(8L)).thenReturn(new BigDecimal("30.00"));

        Map<String, Object> result = dashboardService.creatorDashboard(8L);

        assertEquals(new BigDecimal("10.00"), result.get("tipIncome"));
        assertEquals(new BigDecimal("30.00"), result.get("purchaseIncome"));
    }
}
