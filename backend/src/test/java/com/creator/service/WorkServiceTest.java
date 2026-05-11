package com.creator.service;

import com.creator.entity.User;
import com.creator.entity.Work;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.LikeMapper;
import com.creator.mapper.PurchaseMapper;
import com.creator.mapper.UserMapper;
import com.creator.mapper.WorkMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkServiceTest {

    @Mock
    private WorkMapper workMapper;

    @Mock
    private CreatorMapper creatorMapper;

    @Mock
    private LikeMapper likeMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private WorkService workService;

    @Test
    void findByIdShouldTreatCreatorsOwnPaidWorkAsPurchased() {
        Work work = new Work();
        work.setId(1L);
        work.setIsPaid(1);
        work.setStatus(1);

        User creatorUser = new User();
        creatorUser.setId(99L);
        work.setCreatorUser(creatorUser);

        when(workMapper.findById(1L)).thenReturn(work);
        when(userMapper.findById(99L)).thenReturn(creatorUser);
        when(likeMapper.findByUserAndTarget(99L, 1L, 1)).thenReturn(null);
        Work result = workService.findById(1L, 99L);

        assertTrue(result.getIsPurchased(), "创作者本人查看自己的付费作品应直接视为已解锁");
        assertFalse(Boolean.TRUE.equals(result.getIsLiked()));
    }

    @Test
    void findByIdShouldHidePaidContentForUnpurchasedViewer() {
        Work work = new Work();
        work.setId(2L);
        work.setIsPaid(1);
        work.setStatus(1);
        work.setContent("这里是完整付费正文");
        work.setMediaUrl("https://cdn.example.com/secret.mp4");

        User creatorUser = new User();
        creatorUser.setId(88L);
        work.setCreatorUser(creatorUser);

        when(workMapper.findById(2L)).thenReturn(work);
        User viewer = new User();
        viewer.setId(7L);
        viewer.setRole(0);
        viewer.setStatus(1);
        when(userMapper.findById(7L)).thenReturn(viewer);
        when(likeMapper.findByUserAndTarget(7L, 2L, 1)).thenReturn(null);
        when(purchaseMapper.findByUserAndWork(7L, 2L)).thenReturn(null);

        Work result = workService.findById(2L, 7L);

        assertFalse(Boolean.TRUE.equals(result.getIsPurchased()));
        assertFalse("这里是完整付费正文".equals(result.getContent()));
        assertEquals(null, result.getMediaUrl(), "未购买用户不应拿到完整媒体地址");
    }

    @Test
    void findByIdShouldRejectDraftWorkForRegularViewer() {
        Work work = new Work();
        work.setId(3L);
        work.setIsPaid(0);
        work.setStatus(0);

        User creatorUser = new User();
        creatorUser.setId(88L);
        work.setCreatorUser(creatorUser);

        when(workMapper.findById(3L)).thenReturn(work);
        User viewer = new User();
        viewer.setId(7L);
        viewer.setRole(0);
        viewer.setStatus(1);
        when(userMapper.findById(7L)).thenReturn(viewer);

        RuntimeException error = assertThrows(RuntimeException.class, () -> workService.findById(3L, 7L));

        assertEquals("作品暂不可访问", error.getMessage());
    }
}
