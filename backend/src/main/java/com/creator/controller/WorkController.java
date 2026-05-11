package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.dto.work.WorkCreateRequest;
import com.creator.dto.work.WorkStatusUpdateRequest;
import com.creator.dto.work.WorkUpdateRequest;
import com.creator.entity.Creator;
import com.creator.entity.User;
import com.creator.entity.Work;
import com.creator.service.CreatorService;
import com.creator.service.WorkService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/works")
public class WorkController {
    
    @Autowired
    private WorkService workService;

    @Autowired
    private CreatorService creatorService;
    
    @GetMapping("/{id:\\d+}")
    public Result<Work> getById(@PathVariable Long id) {
        User currentUser = AuthContext.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        Work work = workService.findById(id, userId);
        if (work != null) {
            workService.incrementViewCount(id);
        }
        return Result.success(work);
    }
    
    @GetMapping
    public Result<PageResult<Work>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) Integer isPaid,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        User currentUser = AuthContext.getCurrentUser();
        Integer effectiveStatus = resolveVisibleStatus(currentUser, creatorId, status);
        return Result.success(workService.findAll(keyword, creatorId, isPaid, effectiveStatus, page, size));
    }
    
    @GetMapping("/popular")
    public Result<List<Work>> popular(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(workService.findPopular(limit));
    }
    
    @GetMapping("/latest")
    public Result<List<Work>> latest(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(workService.findLatest(limit));
    }
    
    @PostMapping
    public Result<Work> create(@Valid @RequestBody WorkCreateRequest request) {
        User currentUser = AuthHelper.requireCreator();
        Creator creator = creatorService.findByUserId(currentUser.getId());
        if (creator == null || creator.getStatus() == null || creator.getStatus() != 1) {
            throw new ForbiddenException("当前账号不是已通过审核的创作者");
        }
        Work work = toWork(request);
        work.setCreatorId(creator.getId());
        return Result.success(workService.create(work));
    }
    
    @PutMapping("/{id:\\d+}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody WorkUpdateRequest request) {
        requireWorkOwnerOrAdmin(id);
        Work work = toWork(request);
        work.setId(id);
        workService.update(work);
        return Result.success();
    }
    
    @PutMapping("/{id:\\d+}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody WorkStatusUpdateRequest request) {
        User currentUser = AuthHelper.requireLogin();
        if (!AuthHelper.isAdmin(currentUser)) {
            requireWorkOwnerOrAdmin(id);
        }
        workService.updateStatus(id, request.getStatus());
        return Result.success();
    }
    
    @DeleteMapping("/{id:\\d+}")
    public Result<Void> delete(@PathVariable Long id) {
        requireWorkOwnerOrAdmin(id);
        workService.delete(id);
        return Result.success();
    }

    private void requireWorkOwnerOrAdmin(Long workId) {
        User currentUser = AuthHelper.requireLogin();
        if (AuthHelper.isAdmin(currentUser)) {
            return;
        }
        if (currentUser.getRole() == null || currentUser.getRole() < 1) {
            throw new ForbiddenException("无权限操作该作品");
        }
        Work existing = workService.findById(workId, currentUser.getId());
        if (existing == null || existing.getCreatorUser() == null || !currentUser.getId().equals(existing.getCreatorUser().getId())) {
            throw new ForbiddenException("无权限操作该作品");
        }
    }

    private Integer resolveVisibleStatus(User currentUser, Long creatorId, Integer requestedStatus) {
        if (AuthHelper.isAdmin(currentUser)) {
            return requestedStatus;
        }
        if (creatorId != null && currentUser != null) {
            Creator creator = creatorService.findById(creatorId);
            if (creator != null && currentUser.getId().equals(creator.getUserId())) {
                return requestedStatus;
            }
        }
        return 1;
    }

    private Work toWork(WorkCreateRequest request) {
        Work work = new Work();
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCoverUrl(request.getCoverUrl());
        work.setMediaUrl(request.getMediaUrl());
        work.setMediaType(request.getMediaType());
        work.setIsPaid(request.getIsPaid());
        work.setPrice(request.getIsPaid() != null && request.getIsPaid() == 0 ? java.math.BigDecimal.ZERO : request.getPrice());
        return work;
    }

    private Work toWork(WorkUpdateRequest request) {
        Work work = new Work();
        work.setTitle(request.getTitle());
        work.setContent(request.getContent());
        work.setCoverUrl(request.getCoverUrl());
        work.setMediaUrl(request.getMediaUrl());
        work.setMediaType(request.getMediaType());
        work.setIsPaid(request.getIsPaid());
        work.setPrice(request.getIsPaid() != null && request.getIsPaid() == 0 ? java.math.BigDecimal.ZERO : request.getPrice());
        return work;
    }
}
