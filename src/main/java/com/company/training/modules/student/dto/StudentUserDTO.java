package com.company.training.modules.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StudentUserDTO {
    /**
     * 学生用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 20, message = "用户名不能超过20个字符")
    private String username;
    /**
     * 学生密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    /**
     * 学生姓名
     */
    @NotBlank(message = "学生姓名不能为空")
    @Size(max = 20, message = "学生姓名不能超过20个字符")
    private String stuName;
    /**
     * 学生总学习时长(单位:分钟)
     */
    private Long stuStudyTime;
    /**
     * 学生积分
     */
    private Long stuScore;
    /**
     * 学生打卡记录(7位字符串)
     */
    @Size(max = 100, message = "打卡记录过长")
    private String clock;
    /**
     * 部门
     */
    @Size(max = 50, message = "部门不能超过50个字符")
    private String department;
    /**
     * 手机号
     */
    @Size(max = 20, message = "手机号不能超过20个字符")
    private String phone;
    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;
}
