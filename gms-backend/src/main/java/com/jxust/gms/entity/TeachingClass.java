package com.jxust.gms.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TeachingClass {
    private Long tcId;
    private String tcCode;
    private Long courseId;
    private Long semesterId;
    private Long teacherId;
    private Integer capacity;
    private BigDecimal usualRatio;
    private BigDecimal midtermRatio;
    private BigDecimal finalRatio;
    private String schedule;
    private Integer dayOfWeek;
    private Integer startPeriod;
    private Integer endPeriod;
    private String room;
    private Integer status;
    private LocalDateTime createdAt;
    // 以下为联表查询的展示字段
    private String courseCode;
    private String courseName;
    private String courseType;
    private BigDecimal credit;
    private String semesterName;
    private String semesterCode;
    private String teacherName;
    private String teacherNo;
    private Integer enrolledCount;
}
