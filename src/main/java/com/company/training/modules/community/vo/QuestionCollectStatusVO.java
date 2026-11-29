package com.company.training.modules.community.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 问题收藏状态。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionCollectStatusVO {

    private Boolean collected;
}
