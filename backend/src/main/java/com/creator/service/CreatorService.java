package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.Creator;
import com.creator.entity.User;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.UserMapper;
import com.creator.support.auth.AuthContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CreatorService {

    private static final Logger logger = LoggerFactory.getLogger(CreatorService.class);
    
    @Autowired
    private CreatorMapper creatorMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    public Creator findById(Long id) {
        return creatorMapper.findById(id);
    }
    
    public Creator findByUserId(Long userId) {
        return creatorMapper.findByUserId(userId);
    }
    
    public PageResult<Creator> findAll(String keyword, Integer status, String category, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            creatorMapper.findAll(keyword, status, category, offset, size),
            creatorMapper.countAll(keyword, status, category),
            page, size
        );
    }
    
    public List<Creator> findPopular(Integer limit) {
        return creatorMapper.findPopular(limit);
    }
    
    @Transactional
    public Creator apply(Creator creator) {
        Creator exists = creatorMapper.findByUserId(creator.getUserId());
        if (exists != null) {
            throw new RuntimeException("已提交过申请");
        }
        creator.setStatus(0);
        creator.setFansCount(0);
        creator.setWorksCount(0);
        creator.setTotalIncome(BigDecimal.ZERO);
        creatorMapper.insert(creator);
        logger.info("creator apply submitted operatorUserId={} creatorId={} category={}",
                creator.getUserId(), creator.getId(), creator.getCategory());
        return creator;
    }
    
    @Transactional
    public void approve(Long id) {
        Creator creator = creatorMapper.findById(id);
        if (creator == null) {
            throw new RuntimeException("创作者不存在");
        }
        creatorMapper.updateStatus(id, 1, null);
        // 只有普通用户才需要升级角色为创作者，管理员不降级
        User user = userMapper.findById(creator.getUserId());
        if (user != null && user.getRole() == 0) {
            User updateUser = new User();
            updateUser.setId(creator.getUserId());
            updateUser.setRole(1);
            userMapper.update(updateUser);
        }
        logger.info("creator approved operatorUserId={} creatorId={} targetUserId={}",
                currentOperatorId(), id, creator.getUserId());
    }
    
    @Transactional
    public void reject(Long id, String reason) {
        Creator creator = creatorMapper.findById(id);
        if (creator == null) {
            throw new RuntimeException("创作者不存在");
        }
        creatorMapper.updateStatus(id, 2, reason);
        logger.info("creator rejected operatorUserId={} creatorId={} targetUserId={} reason={}",
                currentOperatorId(), id, creator.getUserId(), reason);
    }
    
    @Transactional
    public void update(Creator creator) {
        creatorMapper.update(creator);
    }
    
    @Transactional
    public void incrementFansCount(Long id, Integer delta) {
        creatorMapper.incrementFansCount(id, delta);
    }
    
    @Transactional
    public void incrementWorksCount(Long id, Integer delta) {
        creatorMapper.incrementWorksCount(id, delta);
    }
    
    @Transactional
    public void incrementIncome(Long id, BigDecimal amount) {
        creatorMapper.incrementIncome(id, amount);
    }

    private Long currentOperatorId() {
        User currentUser = AuthContext.getCurrentUser();
        return currentUser != null ? currentUser.getId() : null;
    }
}
