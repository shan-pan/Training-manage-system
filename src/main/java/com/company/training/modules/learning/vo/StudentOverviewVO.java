package com.company.training.modules.learning.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 学生首页/个人中心概览。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentOverviewVO {

    private Long score;

    private Long studyMinutes;

    private Long studySeconds;

    private Integer classCount;

    private Integer collectionCount;

    private Integer checkinStreak;
}
