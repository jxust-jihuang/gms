package com.jxust.gms.entity;

import lombok.Data;

@Data
public class ExamArrangement {
    private Long examId;
    private Long semesterId;
    private Long tcId;
    private String examName;
    private String examDate;
    private String startTime;
    private String endTime;
    private String room;
    private String remark;
}
