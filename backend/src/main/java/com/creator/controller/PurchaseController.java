package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.dto.purchase.PurchaseRequest;
import com.creator.entity.Creator;
import com.creator.entity.Purchase;
import com.creator.entity.User;
import com.creator.service.CreatorService;
import com.creator.service.PurchaseService;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    
    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private CreatorService creatorService;
    
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long workId) {
        User currentUser = AuthHelper.requireLogin();
        return Result.success(purchaseService.hasPurchased(currentUser.getId(), workId));
    }
    
    @GetMapping("/user/{userId:\\d+}")
    public Result<PageResult<Purchase>> listByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        AuthHelper.requireSelfOrAdmin(userId);
        return Result.success(purchaseService.findByUserId(userId, page, size));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}/total")
    public Result<BigDecimal> totalByCreator(@PathVariable Long creatorId) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(purchaseService.sumByCreatorId(creatorId));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}/stats")
    public Result<List<Map<String, Object>>> stats(
            @PathVariable Long creatorId,
            @RequestParam(defaultValue = "30") Integer days) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(purchaseService.getStats(creatorId, days));
    }
    
    @PostMapping
    public Result<Purchase> purchase(@Valid @RequestBody PurchaseRequest request) {
        User currentUser = AuthHelper.requireLogin();
        return Result.success(purchaseService.purchase(currentUser.getId(), request.getWorkId()));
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
