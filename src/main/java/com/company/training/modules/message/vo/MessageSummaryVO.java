package com.company.training.modules.message.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 各类型未读消息数。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MessageSummaryVO {

    private Integer type;

    private Long count;
}
