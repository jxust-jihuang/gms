package com.jxust.gms.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CourseEnrollment {
    private Long enrollId;
    private Long tcId;
    private Long studentId;
    private LocalDateTime enrolledAt;
    private Integer status;
}
