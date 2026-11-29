package com.company.training.modules.interaction.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 课程评价统计。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppraiseStatisticsVO {

    private Double averageScore;

    private Integer totalCount;

    private List<AppraiseVO> appraises;
}
