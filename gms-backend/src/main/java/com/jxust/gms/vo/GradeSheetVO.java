package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 成绩单中的一行（某个学生在某教学班的成绩） */
@Data
public class GradeSheetVO {
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private Long gradeId;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String status;
}
