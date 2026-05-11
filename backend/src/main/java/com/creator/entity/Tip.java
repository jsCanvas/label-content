package com.creator.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Tip {
    private Long id;
    private Long userId;
    private Long creatorId;
    private Long workId;
    private BigDecimal amount;
    private String message;
    private LocalDateTime createdAt;
    
    // 关联字段
    private User user;
    private Creator creator;
    private Work work;
}
