package com.jxust.gms.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class College {
    private Long collegeId;
    @NotBlank(message = "学院代码不能为空")
    private String collegeCode;
    @NotBlank(message = "学院名称不能为空")
    private String collegeName;
}
