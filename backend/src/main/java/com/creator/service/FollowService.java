package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.Follow;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.FollowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowService {
    
    @Autowired
    private FollowMapper followMapper;
    
    @Autowired
    private CreatorMapper creatorMapper;
    
    public boolean isFollowing(Long userId, Long creatorId) {
        return followMapper.findByUserAndCreator(userId, creatorId) != null;
    }
    
    public PageResult<Follow> findByUserId(Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            followMapper.findByUserId(userId, offset, size),
            followMapper.countByUserId(userId),
            page, size
        );
    }
    
    public PageResult<Follow> findByCreatorId(Long creatorId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            followMapper.findByCreatorId(creatorId, offset, size),
            followMapper.countByCreatorId(creatorId),
            page, size
        );
    }
    
    @Transactional
    public void follow(Long userId, Long creatorId) {
        Follow exists = followMapper.findByUserAndCreator(userId, creatorId);
        if (exists != null) {
            throw new RuntimeException("已关注该创作者");
        }
        Follow follow = new Follow();
        follow.setUserId(userId);
        follow.setCreatorId(creatorId);
        followMapper.insert(follow);
        creatorMapper.incrementFansCount(creatorId, 1);
    }
    
    @Transactional
    public void unfollow(Long userId, Long creatorId) {
        Follow exists = followMapper.findByUserAndCreator(userId, creatorId);
        if (exists == null) {
            throw new RuntimeException("未关注该创作者");
        }
        followMapper.delete(userId, creatorId);
        creatorMapper.incrementFansCount(creatorId, -1);
    }
}
