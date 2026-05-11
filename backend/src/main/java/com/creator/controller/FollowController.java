package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.entity.Creator;
import com.creator.entity.Follow;
import com.creator.entity.User;
import com.creator.service.CreatorService;
import com.creator.service.FollowService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/follows")
public class FollowController {
    
    @Autowired
    private FollowService followService;

    @Autowired
    private CreatorService creatorService;
    
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long creatorId) {
        User currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            return Result.success(false);
        }
        return Result.success(followService.isFollowing(currentUser.getId(), creatorId));
    }
    
    @GetMapping("/user/{userId:\\d+}")
    public Result<PageResult<Follow>> listByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        AuthHelper.requireSelfOrAdmin(userId);
        return Result.success(followService.findByUserId(userId, page, size));
    }
    
    @GetMapping("/creator/{creatorId:\\d+}")
    public Result<PageResult<Follow>> listByCreator(
            @PathVariable Long creatorId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        requireCreatorOwnerOrAdmin(creatorId);
        return Result.success(followService.findByCreatorId(creatorId, page, size));
    }
    
    @PostMapping
    public Result<Void> follow(@RequestBody Map<String, Long> body) {
        User currentUser = AuthHelper.requireLogin();
        followService.follow(currentUser.getId(), body.get("creatorId"));
        return Result.success();
    }
    
    @DeleteMapping
    public Result<Void> unfollow(@RequestParam Long creatorId) {
        User currentUser = AuthHelper.requireLogin();
        followService.unfollow(currentUser.getId(), creatorId);
        return Result.success();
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
