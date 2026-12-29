package com.jxust.gms.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Major {
    private Long majorId;
    @NotBlank(message = "专业代码不能为空")
    private String majorCode;
    @NotBlank(message = "专业名称不能为空")
    private String majorName;
    @NotNull(message = "所属学院不能为空")
    private Long collegeId;
    private Integer duration;
    private String collegeName;
}
