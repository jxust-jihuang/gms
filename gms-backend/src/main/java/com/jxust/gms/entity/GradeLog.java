package com.jxust.gms.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GradeLog {
    private Long logId;
    private Long gradeId;
    private String action;
    private Long operatorId;
    private String beforeValue;
    private String afterValue;
    private String comment;
    private LocalDateTime createdAt;
}
