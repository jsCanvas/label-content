package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.User;
import com.creator.entity.Work;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.LikeMapper;
import com.creator.mapper.PurchaseMapper;
import com.creator.mapper.UserMapper;
import com.creator.mapper.WorkMapper;
import com.creator.support.auth.AuthContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkService {

    private static final Logger logger = LoggerFactory.getLogger(WorkService.class);
    
    @Autowired
    private WorkMapper workMapper;
    
    @Autowired
    private CreatorMapper creatorMapper;
    
    @Autowired
    private LikeMapper likeMapper;
    
    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private UserMapper userMapper;
    
    public Work findById(Long id, Long userId) {
        Work work = workMapper.findById(id);
        if (work == null) {
            return null;
        }

        User viewer = userId != null ? userMapper.findById(userId) : null;
        if (!canAccessWork(work, viewer)) {
            throw new RuntimeException("作品暂不可访问");
        }

        if (viewer != null) {
            work.setIsLiked(likeMapper.findByUserAndTarget(viewer.getId(), id, 1) != null);
        } else {
            work.setIsLiked(false);
        }

        boolean canViewFullContent = canViewFullContent(work, viewer);
        work.setIsPurchased(work.getIsPaid() != null && work.getIsPaid() == 1 && canViewFullContent);
        applyContentAccess(work, canViewFullContent);
        return work;
    }
    
    public PageResult<Work> findAll(String keyword, Long creatorId, Integer isPaid, Integer status, 
                                    Integer page, Integer size) {
        int offset = (page - 1) * size;
        List<Work> works = workMapper.findAll(keyword, creatorId, isPaid, status, offset, size);
        works.forEach(this::applyListPreview);
        return PageResult.of(
            works,
            workMapper.countAll(keyword, creatorId, isPaid, status),
            page, size
        );
    }
    
    public List<Work> findPopular(Integer limit) {
        List<Work> works = workMapper.findPopular(limit);
        works.forEach(this::applyListPreview);
        return works;
    }
    
    public List<Work> findLatest(Integer limit) {
        List<Work> works = workMapper.findLatest(limit);
        works.forEach(this::applyListPreview);
        return works;
    }
    
    @Transactional
    public Work create(Work work) {
        work.setViewCount(0);
        work.setLikeCount(0);
        work.setCommentCount(0);
        work.setStatus(1);
        workMapper.insert(work);
        creatorMapper.incrementWorksCount(work.getCreatorId(), 1);
        logger.info("work published operatorUserId={} workId={} creatorId={} isPaid={} price={}",
                currentOperatorId(), work.getId(), work.getCreatorId(), work.getIsPaid(), work.getPrice());
        return work;
    }
    
    @Transactional
    public void update(Work work) {
        workMapper.update(work);
    }
    
    @Transactional
    public void updateStatus(Long id, Integer status) {
        workMapper.updateStatus(id, status);
        logger.info("work status changed operatorUserId={} workId={} status={}",
                currentOperatorId(), id, status);
    }
    
    @Transactional
    public void incrementViewCount(Long id) {
        workMapper.incrementViewCount(id);
    }
    
    @Transactional
    public void delete(Long id) {
        Work work = workMapper.findById(id);
        if (work != null) {
            workMapper.delete(id);
            creatorMapper.incrementWorksCount(work.getCreatorId(), -1);
        }
    }

    private boolean canAccessWork(Work work, User viewer) {
        if (work.getStatus() != null && work.getStatus() == 1) {
            return true;
        }
        if (viewer == null) {
            return false;
        }
        if (viewer.getRole() != null && viewer.getRole() == 2) {
            return true;
        }
        return work.getCreatorUser() != null && viewer.getId().equals(work.getCreatorUser().getId());
    }

    private boolean canViewFullContent(Work work, User viewer) {
        if (work.getIsPaid() == null || work.getIsPaid() == 0) {
            return true;
        }
        if (viewer == null) {
            return false;
        }
        if (viewer.getRole() != null && viewer.getRole() == 2) {
            return true;
        }
        boolean isOwner = work.getCreatorUser() != null && viewer.getId().equals(work.getCreatorUser().getId());
        return isOwner || purchaseMapper.findByUserAndWork(viewer.getId(), work.getId()) != null;
    }

    private void applyContentAccess(Work work, boolean canViewFullContent) {
        if (Boolean.TRUE.equals(canViewFullContent) || work.getIsPaid() == null || work.getIsPaid() == 0) {
            return;
        }
        work.setContent("该内容为付费内容，购买后可查看完整内容。");
        work.setMediaUrl(null);
    }

    private void applyListPreview(Work work) {
        work.setContent(buildPreview(work.getContent()));
        work.setMediaUrl(null);
    }

    private String buildPreview(String content) {
        if (content == null || content.isBlank()) {
            return "暂无简介";
        }
        String normalized = content.trim();
        return normalized.length() > 120 ? normalized.substring(0, 120) + "..." : normalized;
    }

    private Long currentOperatorId() {
        User currentUser = AuthContext.getCurrentUser();
        return currentUser != null ? currentUser.getId() : null;
    }
}
