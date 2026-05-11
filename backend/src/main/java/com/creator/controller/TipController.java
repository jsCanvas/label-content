package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.dto.tip.TipCreateRequest;
import com.creator.entity.Creator;
import com.creator.entity.Tip;
import com.creator.entity.User;
import com.creator.service.CreatorService;
import com.creator.service.TipService;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tips")
public class TipController {
    
    @Autowired
    private TipService tipService;

    @Autowired
    private CreatorService creatorService;
    
    @GetMapping("/creator/{creatorId:\\d+}")
    public Result<PageResult<Tip>> listByCreator(
            @PathVariable Long creatorId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(tipService.findByCreatorId(creatorId, page, size));
    }
    
    @GetMapping("/user/{userId:\\d+}")
    public Result<PageResult<Tip>> listByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        AuthHelper.requireSelfOrAdmin(userId);
        return Result.success(tipService.findByUserId(userId, page, size));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}/total")
    public Result<BigDecimal> totalByCreator(@PathVariable Long creatorId) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(tipService.sumByCreatorId(creatorId));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}/stats")
    public Result<List<Map<String, Object>>> stats(
            @PathVariable Long creatorId,
            @RequestParam(defaultValue = "30") Integer days) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(tipService.getStats(creatorId, days));
    }
    
    @PostMapping
    public Result<Tip> tip(@Valid @RequestBody TipCreateRequest request) {
        User currentUser = AuthHelper.requireLogin();
        Tip tip = new Tip();
        tip.setUserId(currentUser.getId());
        tip.setCreatorId(request.getCreatorId());
        tip.setWorkId(request.getWorkId());
        tip.setAmount(request.getAmount());
        tip.setMessage(request.getMessage());
        return Result.success(tipService.tip(tip));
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
