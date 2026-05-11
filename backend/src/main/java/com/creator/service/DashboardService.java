package com.creator.service;

import com.creator.entity.Creator;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.UserMapper;
import com.creator.mapper.WorkMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final CreatorMapper creatorMapper;
    private final WorkMapper workMapper;
    private final UserMapper userMapper;
    private final TipService tipService;
    private final PurchaseService purchaseService;

    public DashboardService(CreatorMapper creatorMapper,
                            WorkMapper workMapper,
                            UserMapper userMapper,
                            TipService tipService,
                            PurchaseService purchaseService) {
        this.creatorMapper = creatorMapper;
        this.workMapper = workMapper;
        this.userMapper = userMapper;
        this.tipService = tipService;
        this.purchaseService = purchaseService;
    }

    public Map<String, Object> creatorDashboard(Long creatorId) {
        Creator creator = creatorMapper.findById(creatorId);
        if (creator == null) {
            throw new RuntimeException("创作者不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("fansCount", creator.getFansCount());
        data.put("worksCount", creator.getWorksCount());
        data.put("totalIncome", creator.getTotalIncome());
        data.put("tipIncome", tipService.sumByCreatorId(creatorId));
        data.put("purchaseIncome", purchaseService.sumByCreatorId(creatorId));
        return data;
    }

    public Map<String, Object> incomeTrend(Long creatorId, Integer days) {
        Map<String, Object> data = new HashMap<>();
        data.put("tips", tipService.getStats(creatorId, days));
        data.put("purchases", purchaseService.getStats(creatorId, days));
        return data;
    }

    public Map<String, Object> adminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", userMapper.countAll(null, null));
        data.put("totalCreators", creatorMapper.countAll(null, 1, null));
        data.put("pendingCreators", creatorMapper.countAll(null, 0, null));
        data.put("totalWorks", workMapper.countAll(null, null, null, 1));
        data.put("paidWorks", workMapper.countAll(null, null, 1, 1));
        data.put("popularCreators", creatorMapper.findPopular(5));
        data.put("popularWorks", workMapper.findPopular(5));
        return data;
    }
}
