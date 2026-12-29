package com.jxust.gms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GradeItemDTO {
    @NotNull(message = "学生不能为空")
    private Long studentId;
    @DecimalMin(value = "0", message = "成绩必须在 0～100 之间")
    @DecimalMax(value = "100", message = "成绩必须在 0～100 之间")
    private BigDecimal usualScore;
    @DecimalMin(value = "0", message = "成绩必须在 0～100 之间")
    @DecimalMax(value = "100", message = "成绩必须在 0～100 之间")
    private BigDecimal midtermScore;
    @DecimalMin(value = "0", message = "成绩必须在 0～100 之间")
    @DecimalMax(value = "100", message = "成绩必须在 0～100 之间")
    private BigDecimal finalScore;
}
