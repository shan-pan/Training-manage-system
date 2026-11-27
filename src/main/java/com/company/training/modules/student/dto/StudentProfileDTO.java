package com.company.training.modules.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StudentProfileDTO {
    @NotBlank(message = "学生姓名不能为空")
    @Size(max = 20, message = "学生姓名不能超过20个字符")
    private String stuName;

    @Size(max = 50, message = "部门不能超过50个字符")
    private String department;

    @Size(max = 20, message = "手机号不能超过20个字符")
    private String phone;

    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /** 头像 URL，写入 user.pic */
    private String pic;
}
