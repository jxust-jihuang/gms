package com.jxust.gms.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class Student {
    private Long studentId;
    private String studentNo;
    private Long userId;
    private Long classId;
    private String gender;
    private LocalDate birthDate;
    private Integer enrollmentYear;
    private Integer status;
    // 以下为联表查询的展示字段
    private String realName;
    private String className;
    private String majorName;
    private String collegeName;
    private String phone;
    private String email;
}
