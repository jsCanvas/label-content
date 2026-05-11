package com.creator.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Creator {
    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String introduction;
    private String category;
    private Integer fansCount;
    private Integer worksCount;
    private BigDecimal totalIncome;
    private Integer status; // 0-待审核 1-已通过 2-已拒绝
    private String applyReason;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 关联字段
    private User user;
}
