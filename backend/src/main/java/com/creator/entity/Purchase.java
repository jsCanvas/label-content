package com.creator.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Purchase {
    private Long id;
    private Long userId;
    private Long workId;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    
    // 关联字段
    private User user;
    private Work work;
}
