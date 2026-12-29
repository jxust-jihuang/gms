package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClassRankVO {
    private Integer rankNo;
    private String studentNo;
    private String studentName;
    private BigDecimal weightedScore;
    private BigDecimal avgGpa;
    private BigDecimal totalCredit;
}
