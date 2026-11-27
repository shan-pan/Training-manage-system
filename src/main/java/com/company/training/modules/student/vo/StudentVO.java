package com.company.training.modules.student.vo;

import com.company.training.modules.student.entity.Student;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生列表/详情/个人中心返回结构：在 Student 基础上补充账号与头像。
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class StudentVO extends Student {
    private String username;
    private String pic;
    private String checkinDate;
}
