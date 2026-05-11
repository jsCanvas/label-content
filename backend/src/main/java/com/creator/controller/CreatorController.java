package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.dto.creator.CreatorApplyRequest;
import com.creator.dto.creator.CreatorRejectRequest;
import com.creator.entity.Creator;
import com.creator.entity.User;
import com.creator.service.CreatorService;
import com.creator.service.FollowService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/creators")
public class CreatorController {
    
    @Autowired
    private CreatorService creatorService;
    
    @Autowired
    private FollowService followService;
    
    @GetMapping("/{id:\\d+}")
    public Result<Creator> getById(@PathVariable Long id) {
        Creator creator = creatorService.findById(id);
        User currentUser = AuthContext.getCurrentUser();
        if (creator != null && currentUser != null) {
            Map<String, Object> extra = new HashMap<>();
            extra.put("isFollowing", followService.isFollowing(currentUser.getId(), id));
            // 可以在这里添加更多信息
        }
        return Result.success(creator);
    }
    
    @GetMapping("/user/{userId:\\d+}")
    public Result<Creator> getByUserId(@PathVariable Long userId) {
        AuthHelper.requireSelfOrAdmin(userId);
        return Result.success(creatorService.findByUserId(userId));
    }
    
    @GetMapping
    public Result<PageResult<Creator>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(creatorService.findAll(keyword, status, category, page, size));
    }
    
    @GetMapping("/popular")
    public Result<List<Creator>> popular(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(creatorService.findPopular(limit));
    }
    
    @PostMapping("/apply")
    public Result<Creator> apply(@Valid @RequestBody CreatorApplyRequest request) {
        User currentUser = AuthHelper.requireLogin();
        Creator creator = new Creator();
        creator.setUserId(currentUser.getId());
        creator.setRealName(request.getRealName());
        creator.setIdCard(request.getIdCard());
        creator.setCategory(request.getCategory());
        creator.setIntroduction(request.getIntroduction());
        creator.setApplyReason(request.getApplyReason());
        return Result.success(creatorService.apply(creator));
    }
    
    @PostMapping("/{id:\\d+}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        AuthHelper.requireAdmin();
        creatorService.approve(id);
        return Result.success();
    }
    
    @PostMapping("/{id:\\d+}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody CreatorRejectRequest request) {
        AuthHelper.requireAdmin();
        creatorService.reject(id, request.getReason());
        return Result.success();
    }
    
    @PutMapping("/{id:\\d+}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Creator creator) {
        requireCreatorOwnerOrAdmin(id);
        creator.setId(id);
        creatorService.update(creator);
        return Result.success();
    }

    private void requireCreatorOwnerOrAdmin(Long creatorId) {
        User currentUser = AuthHelper.requireLogin();
        if (AuthHelper.isAdmin(currentUser)) {
            return;
        }
        Creator existing = creatorService.findById(creatorId);
        if (existing == null || !currentUser.getId().equals(existing.getUserId())) {
            throw new ForbiddenException("无权限访问");
        }
    }
}
