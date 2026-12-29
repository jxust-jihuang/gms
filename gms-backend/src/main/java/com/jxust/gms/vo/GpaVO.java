package com.jxust.gms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GpaVO {
    private Long semesterId;
    private String semesterName;
    private BigDecimal avgGpa;
    private BigDecimal weightedScore;
    private BigDecimal totalCredit;
}
