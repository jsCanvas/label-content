package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.Creator;
import com.creator.entity.Tip;
import com.creator.entity.User;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.TipMapper;
import com.creator.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class TipService {

    private static final Logger logger = LoggerFactory.getLogger(TipService.class);
    
    @Autowired
    private TipMapper tipMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CreatorMapper creatorMapper;
    
    public PageResult<Tip> findByCreatorId(Long creatorId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            tipMapper.findByCreatorId(creatorId, offset, size),
            tipMapper.countByCreatorId(creatorId),
            page, size
        );
    }
    
    public PageResult<Tip> findByUserId(Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            tipMapper.findByUserId(userId, offset, size),
            tipMapper.countByUserId(userId),
            page, size
        );
    }
    
    public BigDecimal sumByCreatorId(Long creatorId) {
        return tipMapper.sumByCreatorId(creatorId);
    }
    
    public List<Map<String, Object>> getStats(Long creatorId, Integer days) {
        return tipMapper.statsByCreatorIdGroupByDate(creatorId, days);
    }
    
    @Transactional
    public Tip tip(Tip tip) {
        User user = userMapper.findById(tip.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getBalance().compareTo(tip.getAmount()) < 0) {
            throw new RuntimeException("余额不足");
        }
        
        Creator creator = creatorMapper.findById(tip.getCreatorId());
        if (creator == null) {
            throw new RuntimeException("创作者不存在");
        }
        
        // 扣除用户余额
        userMapper.updateBalance(tip.getUserId(), tip.getAmount().negate());
        // 增加创作者收入
        creatorMapper.incrementIncome(tip.getCreatorId(), tip.getAmount());
        // 增加创作者账户余额
        userMapper.updateBalance(creator.getUserId(), tip.getAmount());
        
        tipMapper.insert(tip);
        logger.info("tip completed userId={} creatorId={} workId={} amount={}",
                tip.getUserId(), tip.getCreatorId(), tip.getWorkId(), tip.getAmount());
        return tip;
    }
}
