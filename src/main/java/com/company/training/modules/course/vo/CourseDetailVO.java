package com.company.training.modules.course.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程详情页聚合返回。
 * <p>
 * 学生个人字段（studentPoints/isCollected/isFancied）在教师端预览时为 null，
 * 通过 {@link JsonInclude} 从 JSON 中省略，保持“教师端不返回学生个人数据”的契约。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseDetailVO {

    /** 课程信息（含教师名称、分类名称） */
    private CourseVO course;

    /** 学生当前积分，仅学生端返回 */
    private Long studentPoints;

    /** 兑换所需积分 */
    private BigDecimal requiredPoints;

    /** 当前学生是否已收藏，仅学生端返回 */
    private Boolean isCollected;

    /** 当前学生是否已点赞，仅学生端返回 */
    private Boolean isFancied;

    /** 点赞总数 */
    private Integer fancyCount;

    /** 收藏总数 */
    private Integer collectionCount;
}
