package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 选课中心与我的选课共用的视图对象 */
@Data
public class EnrollVO {
    private Long enrollId;
    private Long tcId;
    private String tcCode;
    private String courseCode;
    private String courseName;
    private String courseType;
    private BigDecimal credit;
    private String teacherName;
    private String schedule;
    private Integer dayOfWeek;
    private Integer startPeriod;
    private Integer endPeriod;
    private String room;
    private String semesterName;
    private Integer capacity;
    private Integer enrolledCount;
    private LocalDateTime enrolledAt;
    private Integer enrollStatus;
    // 我的选课中展示的已发布成绩
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String gradeStatus;
}
