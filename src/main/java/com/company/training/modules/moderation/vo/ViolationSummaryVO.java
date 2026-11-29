package com.company.training.modules.moderation.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 内容风控统计。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ViolationSummaryVO {

    private Long contextTotal;

    private Long contextViolation;

    private Long imageTotal;

    private Long imageViolation;

    private Long userViolationTotal;

    private Long mutedUsers;
}
