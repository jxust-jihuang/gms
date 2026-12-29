package com.jxust.gms.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Grade {
    private Long gradeId;
    private Long tcId;
    private Long studentId;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private String status;
    private Long enteredBy;
    private LocalDateTime submittedAt;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewComment;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
