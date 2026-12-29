package com.jxust.gms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoticeVO {
    private Long noticeId;
    private String title;
    private String content;
    private String noticeType;
    private String targetType;
    private String targetRole;
    private Long tcId;
    private String targetDesc;
    private String publisherName;
    private Boolean readFlag;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
