package com.creator.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private BigDecimal balance;
    private Integer role; // 0-普通用户 1-创作者 2-管理员
    private Integer status; // 0-禁用 1-正常
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
