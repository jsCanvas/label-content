package com.creator.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Work {
    private Long id;
    private Long creatorId;
    private String title;
    private String content;
    private String coverUrl;
    private String mediaUrl;
    private Integer mediaType; // 0-图文 1-视频
    private Integer isPaid; // 0-免费 1-付费
    private BigDecimal price;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status; // 0-草稿 1-已发布 2-已下架
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 关联字段
    private Creator creator;
    private User creatorUser;
    private Boolean isLiked; // 当前用户是否点赞
    private Boolean isPurchased; // 当前用户是否购买
}
