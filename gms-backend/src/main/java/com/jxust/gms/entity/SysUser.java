package com.jxust.gms.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysUser {
    private Long userId;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
