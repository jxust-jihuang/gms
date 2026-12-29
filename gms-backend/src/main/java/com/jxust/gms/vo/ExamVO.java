package com.jxust.gms.vo;

import lombok.Data;

@Data
public class ExamVO {
    private Long examId;
    private Long semesterId;
    private String semesterName;
    private Long tcId;
    private String tcCode;
    private String courseCode;
    private String courseName;
    private String teacherName;
    private String examName;
    private String examDate;
    private String startTime;
    private String endTime;
    private String room;
    private String remark;
    private Integer studentCount;
}
