package com.jxust.gms.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PendingReviewVO {
    private Long tcId;
    private String tcCode;
    private String courseName;
    private String semesterName;
    private String teacherName;
    private Integer studentCount;
    private LocalDateTime submittedAt;
}
