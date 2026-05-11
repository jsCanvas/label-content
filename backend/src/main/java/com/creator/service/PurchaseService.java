package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.Creator;
import com.creator.entity.Purchase;
import com.creator.entity.User;
import com.creator.entity.Work;
import com.creator.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PurchaseService {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseService.class);
    
    @Autowired
    private PurchaseMapper purchaseMapper;
    
    @Autowired
    private WorkMapper workMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CreatorMapper creatorMapper;
    
    public boolean hasPurchased(Long userId, Long workId) {
        Purchase purchase = purchaseMapper.findByUserAndWork(userId, workId);
        if (purchase != null) {
            return true;
        }
        Work work = workMapper.findById(workId);
        if (work == null) {
            return false;
        }
        Creator creator = creatorMapper.findById(work.getCreatorId());
        return creator != null && creator.getUserId() != null && creator.getUserId().equals(userId);
    }
    
    public PageResult<Purchase> findByUserId(Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            purchaseMapper.findByUserId(userId, offset, size),
            purchaseMapper.countByUserId(userId),
            page, size
        );
    }
    
    public BigDecimal sumByCreatorId(Long creatorId) {
        return purchaseMapper.sumByCreatorId(creatorId);
    }
    
    public List<Map<String, Object>> getStats(Long creatorId, Integer days) {
        return purchaseMapper.statsByCreatorIdGroupByDate(creatorId, days);
    }
    
    @Transactional
    public Purchase purchase(Long userId, Long workId) {
        // 检查是否已购买
        Purchase exists = purchaseMapper.findByUserAndWork(userId, workId);
        if (exists != null) {
            throw new RuntimeException("已购买该内容");
        }
        
        Work work = workMapper.findById(workId);
        if (work == null) {
            throw new RuntimeException("作品不存在");
        }
        if (work.getStatus() == null || work.getStatus() != 1) {
            throw new RuntimeException("作品暂不可购买");
        }
        if (work.getIsPaid() == 0) {
            throw new RuntimeException("该作品为免费内容");
        }
        if (work.getPrice() == null || work.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("付费作品价格无效");
        }
        
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getBalance().compareTo(work.getPrice()) < 0) {
            throw new RuntimeException("余额不足");
        }
        
        Creator creator = creatorMapper.findById(work.getCreatorId());
        if (creator == null) {
            throw new RuntimeException("创作者不存在");
        }
        if (creator.getUserId() != null && creator.getUserId().equals(userId)) {
            throw new RuntimeException("不能购买自己发布的作品");
        }
        
        // 扣除用户余额
        userMapper.updateBalance(userId, work.getPrice().negate());
        // 增加创作者收入
        creatorMapper.incrementIncome(work.getCreatorId(), work.getPrice());
        // 增加创作者账户余额
        userMapper.updateBalance(creator.getUserId(), work.getPrice());
        
        Purchase purchase = new Purchase();
        purchase.setUserId(userId);
        purchase.setWorkId(workId);
        purchase.setAmount(work.getPrice());
        purchaseMapper.insert(purchase);
        logger.info("purchase completed userId={} workId={} creatorId={} amount={}",
                userId, workId, work.getCreatorId(), work.getPrice());
        
        return purchase;
    }
}
