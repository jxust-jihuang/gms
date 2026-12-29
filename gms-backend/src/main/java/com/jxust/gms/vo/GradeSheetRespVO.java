package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 教师成绩录入页面所需的整张成绩单：教学班信息 + 成绩比例 + 学生成绩行 */
@Data
public class GradeSheetRespVO {
    private Long tcId;
    private String tcCode;
    private String courseCode;
    private String courseName;
    private String courseType;
    private BigDecimal credit;
    private Long semesterId;
    private String semesterName;
    private String teacherName;
    private Integer capacity;
    private BigDecimal usualRatio;
    private BigDecimal midtermRatio;
    private BigDecimal finalRatio;
    private String schedule;
    private Integer tcStatus;
    private Integer enrolledCount;
    /** 成绩单整体状态：DRAFT/SUBMITTED/APPROVED/REJECTED */
    private String status;
    private String reviewComment;
    private List<GradeSheetVO> students;
}
