package com.company.training.modules.moderation.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 违规处置结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ViolationHandleVO {

    private Boolean handled;

    private Long uid;
}
