package com.creator.service;

import com.creator.entity.Creator;
import com.creator.entity.Work;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.PurchaseMapper;
import com.creator.mapper.UserMapper;
import com.creator.mapper.WorkMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private WorkMapper workMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private CreatorMapper creatorMapper;

    @InjectMocks
    private PurchaseService purchaseService;

    @Test
    void hasPurchasedShouldTreatOwnerAsPurchased() {
        Work work = new Work();
        work.setId(6L);
        work.setCreatorId(9L);

        Creator creator = new Creator();
        creator.setId(9L);
        creator.setUserId(100L);

        when(purchaseMapper.findByUserAndWork(100L, 6L)).thenReturn(null);
        when(workMapper.findById(6L)).thenReturn(work);
        when(creatorMapper.findById(9L)).thenReturn(creator);

        assertTrue(purchaseService.hasPurchased(100L, 6L));
    }

    @Test
    void purchaseShouldRejectPaidWorkWithNonPositivePrice() {
        Work work = new Work();
        work.setId(7L);
        work.setCreatorId(9L);
        work.setIsPaid(1);
        work.setPrice(java.math.BigDecimal.ZERO);
        work.setStatus(1);

        when(purchaseMapper.findByUserAndWork(100L, 7L)).thenReturn(null);
        when(workMapper.findById(7L)).thenReturn(work);

        RuntimeException error = assertThrows(RuntimeException.class, () -> purchaseService.purchase(100L, 7L));

        assertEquals("付费作品价格无效", error.getMessage());
    }
}
