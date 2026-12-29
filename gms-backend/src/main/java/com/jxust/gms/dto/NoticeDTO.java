package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoticeDTO {
    @NotBlank(message = "通知标题不能为空")
    private String title;
    @NotBlank(message = "通知内容不能为空")
    private String content;
    private String noticeType = "NOTICE";
    private String targetType = "ALL";
    private String targetRole;
    private Long tcId;
}
