package com.jxust.gms.vo;

import lombok.Data;

@Data
public class ScheduleItemVO {
    private Long tcId;
    private String tcCode;
    private String courseCode;
    private String courseName;
    private String teacherName;
    private Integer dayOfWeek;
    private Integer startPeriod;
    private Integer endPeriod;
    private String room;
    private String schedule;
    private Integer status;
}
