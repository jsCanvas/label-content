package com.creator.controller;

import com.creator.common.Result;
import com.creator.entity.User;
import com.creator.service.LikeService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {
    
    @Autowired
    private LikeService likeService;
    
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long targetId,
                                 @RequestParam Integer targetType) {
        User currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            return Result.success(false);
        }
        return Result.success(likeService.isLiked(currentUser.getId(), targetId, targetType));
    }
    
    @PostMapping
    public Result<Void> like(@RequestBody Map<String, Object> body) {
        User currentUser = AuthHelper.requireLogin();
        Long targetId = Long.valueOf(body.get("targetId").toString());
        Integer targetType = Integer.valueOf(body.get("targetType").toString());
        likeService.like(currentUser.getId(), targetId, targetType);
        return Result.success();
    }
    
    @DeleteMapping
    public Result<Void> unlike(@RequestParam Long targetId,
                               @RequestParam Integer targetType) {
        User currentUser = AuthHelper.requireLogin();
        likeService.unlike(currentUser.getId(), targetId, targetType);
        return Result.success();
    }
    
    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestBody Map<String, Object> body) {
        User currentUser = AuthHelper.requireLogin();
        Long targetId = Long.valueOf(body.get("targetId").toString());
        Integer targetType = Integer.valueOf(body.get("targetType").toString());
        return Result.success(likeService.toggle(currentUser.getId(), targetId, targetType));
    }
}
