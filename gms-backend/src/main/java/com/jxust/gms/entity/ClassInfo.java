package com.jxust.gms.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClassInfo {
    private Long classId;
    @NotBlank(message = "班级代码不能为空")
    private String classCode;
    @NotBlank(message = "班级名称不能为空")
    private String className;
    @NotNull(message = "所属专业不能为空")
    private Long majorId;
    @NotNull(message = "入学年级不能为空")
    private Integer gradeYear;
    private String counselor;
    private String majorName;
    private String collegeName;
}
