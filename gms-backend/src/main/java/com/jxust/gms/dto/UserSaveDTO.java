package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserSaveDTO {
    private Long userId;
    @NotBlank(message = "登录名不能为空")
    private String username;
    @NotBlank(message = "姓名不能为空")
    private String realName;
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "ADMIN|TEACHER|STUDENT", message = "角色不合法")
    private String role;
    private String phone;
    private String email;
    /** 新增时可选，不填则使用初始密码 */
    private String password;
    private Integer status;
}
