package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentSaveDTO {
    private Long studentId;
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "\\d{10}", message = "学号必须为 10 位数字")
    private String studentNo;
    @NotBlank(message = "姓名不能为空")
    private String realName;
    @NotNull(message = "班级不能为空")
    private Long classId;
    private String gender;
    private LocalDate birthDate;
    private Integer enrollmentYear;
    private String phone;
    private String email;
    private Integer status;
}
