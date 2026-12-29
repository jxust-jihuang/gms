package com.jxust.gms.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class Semester {
    private Long semesterId;
    @NotBlank(message = "学期编号不能为空")
    private String semesterCode;
    @NotBlank(message = "学期名称不能为空")
    private String semesterName;
    @NotNull(message = "开学日期不能为空")
    private LocalDate startDate;
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    private Integer isCurrent;
}
