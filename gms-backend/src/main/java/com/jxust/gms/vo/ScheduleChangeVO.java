package com.jxust.gms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScheduleChangeVO {
    private Long changeId;
    private String changeNo;
    private Long tcId;
    private String tcCode;
    private String courseName;
    private Long semesterId;
    private String semesterName;
    private String teacherName;
    private Long applicantId;
    private String changeType;
    private Integer oldDay;
    private Integer oldStart;
    private Integer oldEnd;
    private String oldRoom;
    private Integer newDay;
    private Integer newStart;
    private Integer newEnd;
    private String newRoom;
    private String reason;
    private String status;
    private String reviewerName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewedAt;
    private String reviewComment;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
