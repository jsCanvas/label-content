package com.creator.service;

import com.creator.entity.Like;
import com.creator.mapper.CommentMapper;
import com.creator.mapper.LikeMapper;
import com.creator.mapper.WorkMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {
    
    @Autowired
    private LikeMapper likeMapper;
    
    @Autowired
    private WorkMapper workMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    public boolean isLiked(Long userId, Long targetId, Integer targetType) {
        return likeMapper.findByUserAndTarget(userId, targetId, targetType) != null;
    }
    
    @Transactional
    public void like(Long userId, Long targetId, Integer targetType) {
        Like exists = likeMapper.findByUserAndTarget(userId, targetId, targetType);
        if (exists != null) {
            throw new RuntimeException("已点赞");
        }
        
        Like like = new Like();
        like.setUserId(userId);
        like.setTargetId(targetId);
        like.setTargetType(targetType);
        likeMapper.insert(like);
        
        // 更新点赞数
        if (targetType == 1) {
            workMapper.incrementLikeCount(targetId, 1);
        } else if (targetType == 2) {
            commentMapper.incrementLikeCount(targetId, 1);
        }
    }
    
    @Transactional
    public void unlike(Long userId, Long targetId, Integer targetType) {
        Like exists = likeMapper.findByUserAndTarget(userId, targetId, targetType);
        if (exists == null) {
            throw new RuntimeException("未点赞");
        }
        
        likeMapper.delete(userId, targetId, targetType);
        
        // 更新点赞数
        if (targetType == 1) {
            workMapper.incrementLikeCount(targetId, -1);
        } else if (targetType == 2) {
            commentMapper.incrementLikeCount(targetId, -1);
        }
    }
    
    @Transactional
    public boolean toggle(Long userId, Long targetId, Integer targetType) {
        Like exists = likeMapper.findByUserAndTarget(userId, targetId, targetType);
        if (exists != null) {
            unlike(userId, targetId, targetType);
            return false;
        } else {
            like(userId, targetId, targetType);
            return true;
        }
    }
}
