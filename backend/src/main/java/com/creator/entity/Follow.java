package com.creator.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Follow {
    private Long id;
    private Long userId;
    private Long creatorId;
    private LocalDateTime createdAt;
    
    // 关联字段
    private User user;
    private Creator creator;
}
