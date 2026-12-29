package com.jxust.gms.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Course {
    private Long courseId;
    @NotBlank(message = "课程编号不能为空")
    private String courseCode;
    @NotBlank(message = "课程名称不能为空")
    private String courseName;
    @NotNull(message = "学分不能为空")
    private BigDecimal credit;
    @NotNull(message = "学时不能为空")
    private Integer hours;
    @NotBlank(message = "课程性质不能为空")
    private String courseType;
    @NotNull(message = "开课学院不能为空")
    private Long collegeId;
    private Integer status;
    private String collegeName;
}
