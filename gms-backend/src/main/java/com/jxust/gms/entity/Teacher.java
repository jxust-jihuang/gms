package com.jxust.gms.entity;

import lombok.Data;

@Data
public class Teacher {
    private Long teacherId;
    private String teacherNo;
    private Long userId;
    private Long collegeId;
    private String title;
    // 以下为联表查询的展示字段
    private String realName;
    private String collegeName;
    private String phone;
    private String email;
}
