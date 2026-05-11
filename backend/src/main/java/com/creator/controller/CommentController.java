package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.dto.comment.CommentCreateRequest;
import com.creator.entity.Comment;
import com.creator.entity.User;
import com.creator.service.CommentService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import com.creator.support.auth.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @GetMapping("/work/{workId:\\d+}")
    public Result<PageResult<Comment>> listByWork(
            @PathVariable Long workId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        User currentUser = AuthContext.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        return Result.success(commentService.findByWorkId(workId, userId, page, size));
    }
    
    @PostMapping
    public Result<Comment> create(@Valid @RequestBody CommentCreateRequest request) {
        User currentUser = AuthHelper.requireLogin();
        Comment comment = new Comment();
        comment.setUserId(currentUser.getId());
        comment.setWorkId(request.getWorkId());
        comment.setParentId(request.getParentId());
        comment.setContent(request.getContent());
        return Result.success(commentService.create(comment));
    }
    
    @DeleteMapping("/{id:\\d+}")
    public Result<Void> delete(@PathVariable Long id) {
        User currentUser = AuthHelper.requireLogin();
        Comment comment = commentService.findById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!AuthHelper.isAdmin(currentUser) && !currentUser.getId().equals(comment.getUserId())) {
            throw new ForbiddenException("无权限删除该评论");
        }
        commentService.delete(id);
        return Result.success();
    }
}
