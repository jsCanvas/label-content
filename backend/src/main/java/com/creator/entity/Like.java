package com.creator.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Like {
    private Long id;
    private Long userId;
    private Long targetId;
    private Integer targetType; // 1-作品 2-评论
    private LocalDateTime createdAt;
}
