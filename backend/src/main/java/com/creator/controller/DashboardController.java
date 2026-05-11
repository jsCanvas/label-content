package com.creator.controller;

import com.creator.common.Result;
import com.creator.entity.Creator;
import com.creator.entity.User;
import com.creator.service.CreatorService;
import com.creator.service.DashboardService;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private CreatorService creatorService;
    
    @GetMapping("/creator/{creatorId:\\d+}")
    public Result<Map<String, Object>> creatorDashboard(@PathVariable Long creatorId) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(dashboardService.creatorDashboard(creatorId));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}/income-trend")
    public Result<Map<String, Object>> incomeTrend(
            @PathVariable Long creatorId,
            @RequestParam(defaultValue = "30") Integer days) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(dashboardService.incomeTrend(creatorId, days));
    }
    
    @GetMapping("/admin")
    public Result<Map<String, Object>> adminDashboard() {
        AuthHelper.requireAdmin();
        return Result.success(dashboardService.adminDashboard());
    }

    private void requireCreatorOwnerOrAdmin(Long creatorId) {
        User currentUser = AuthHelper.requireLogin();
        if (AuthHelper.isAdmin(currentUser)) {
            return;
        }
        Creator creator = creatorService.findById(creatorId);
        if (creator == null || !currentUser.getId().equals(creator.getUserId())) {
            throw new ForbiddenException("无权限访问");
        }
    }
}
