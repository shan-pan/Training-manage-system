package com.company.training.modules.student.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 课程购买状态。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CoursePurchasedVO {

    private Boolean purchased;

    public CoursePurchasedVO() {
    }

    public CoursePurchasedVO(Boolean purchased) {
        this.purchased = purchased;
    }
}
