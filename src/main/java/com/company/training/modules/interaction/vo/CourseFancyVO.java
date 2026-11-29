package com.company.training.modules.interaction.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生课程点赞记录。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseFancyVO {

    private Long fancyId;

    private Long stuId;

    private Long couId;

    private LocalDateTime fancyTime;

    private String courseName;

    private String courseImg;

    private BigDecimal coursePrice;

    private String courseDescription;
}
