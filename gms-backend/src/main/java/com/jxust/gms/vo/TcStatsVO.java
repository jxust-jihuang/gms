package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TcStatsVO {
    private Long tcId;
    private String tcCode;
    private String courseName;
    private String teacherName;
    private String semesterName;
    private String className;
    private Integer studentCount;
    private BigDecimal avgScore;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private List<ScoreDistVO> distribution;
}
