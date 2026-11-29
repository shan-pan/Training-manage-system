package com.company.training.modules.learning.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 积分卡片：总积分 / 今日净变动 / 本周净变动。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScoreSummaryVO {

    private Long total;

    private Long today;

    private Long week;
}
