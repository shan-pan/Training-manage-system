package com.company.training.modules.teacher.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TeacherUserDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(max = 20, message = "用户名不能超过20个字符")
    private String username;

    /** 新增时必填；编辑时可为空表示不修改密码 */
    private String password;

    @NotBlank(message = "教师姓名不能为空")
    @Size(max = 20, message = "教师姓名不能超过20个字符")
    private String teaName;

    @Size(max = 255, message = "头像地址过长")
    private String pic;

    private Integer coursNum;
}
