package com.company.training.modules.student.vo;

import com.company.training.modules.order.entity.StudentOrderDetail;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 已购课程列表。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchasedCourseListVO {

    private List<StudentOrderDetail> data;

    private Integer total;
}
