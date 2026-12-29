package com.jxust.gms.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Notice {
    private Long noticeId;
    private String title;
    private String content;
    private String noticeType;
    private String targetType;
    private String targetRole;
    private Long tcId;
    private Long publisherId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
