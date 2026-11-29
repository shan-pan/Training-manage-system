package com.company.training.modules.interaction.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生课程收藏记录。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseCollectionVO {

    private Long collectionId;

    private Long stuId;

    private Long couId;

    private LocalDateTime collectionTime;

    private String courseName;

    private String courseImg;

    private BigDecimal coursePrice;

    private String courseDescription;
}
