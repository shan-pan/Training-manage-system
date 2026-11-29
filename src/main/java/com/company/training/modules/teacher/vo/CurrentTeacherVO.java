package com.company.training.modules.teacher.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 当前登录教师信息。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrentTeacherVO {

    private Long id;

    private String username;

    private String teaName;

    private String pic;

    private Integer coursNum;

    private Integer role;
}
