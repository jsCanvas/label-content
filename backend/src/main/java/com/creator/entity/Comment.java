package com.creator.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Comment {
    private Long id;
    private Long workId;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Integer status; // 0-已删除 1-正常
    private LocalDateTime createdAt;
    
    // 关联字段
    private User user;
    private List<Comment> replies;
    private Boolean isLiked; // 当前用户是否点赞
}
