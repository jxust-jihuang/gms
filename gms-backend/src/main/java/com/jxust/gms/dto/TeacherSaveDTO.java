package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherSaveDTO {
    private Long teacherId;
    @NotBlank(message = "工号不能为空")
    private String teacherNo;
    @NotBlank(message = "姓名不能为空")
    private String realName;
    @NotNull(message = "所属学院不能为空")
    private Long collegeId;
    private String title;
    private String phone;
    private String email;
}
