package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StudentGradeVO {
    private Long semesterId;
    private String semesterName;
    private String courseCode;
    private String courseName;
    private String courseType;
    private BigDecimal credit;
    private String teacherName;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
}
