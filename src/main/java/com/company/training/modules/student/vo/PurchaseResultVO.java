package com.company.training.modules.student.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 购买课程结果。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseResultVO {

    private Boolean success;

    private String message;
}
