package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 购物车中课程的简要信息。
 * <p>
 * 对应 {@code CourseMapper.selectCourseById} 的查询结果，用于加购成功后回显课程信息。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartCourseVO {

    /** 课程ID */
    private Long couId;

    /** 课程名称 */
    private String couName;

    /** 课程简介 */
    private String couIntroduction;

    /** 课程封面 */
    private String couPic;

    /** 课程价格（单位：元） */
    private BigDecimal couPrice;

    /** 课程分类ID */
    private Long couTypeId;

    /** 课程父分类ID */
    private Long couParTypeId;

    /** 章节数 */
    private Integer couCataNum;

    /** 收藏数 */
    private Long couCollNum;

    /** 点赞数 */
    private Long couLikeNum;

    /** 点击量 */
    private Long clicks;

    /** 购买量 */
    private Long purchase;

    /** 课程状态：0草稿，1上架，2下架 */
    private Integer status;

    /** 授课教师名称 */
    private String teaName;

    /** 课程分类名称 */
    private String typeName;

    /**
     * 将 MyBatis 返回的课程 Map 转换为 VO。
     */
    public static CartCourseVO fromMap(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        CartCourseVO vo = new CartCourseVO();
        vo.setCouId(toLong(map.get("couId")));
        vo.setCouName((String) map.get("couName"));
        vo.setCouIntroduction((String) map.get("couIntroduction"));
        vo.setCouPic((String) map.get("couPic"));
        vo.setCouPrice(toBigDecimal(map.get("couPrice")));
        vo.setCouTypeId(toLong(map.get("couTypeId")));
        vo.setCouParTypeId(toLong(map.get("couParTypeId")));
        vo.setCouCataNum(toInteger(map.get("couCataNum")));
        vo.setCouCollNum(toLong(map.get("couCollNum")));
        vo.setCouLikeNum(toLong(map.get("couLikeNum")));
        vo.setClicks(toLong(map.get("clicks")));
        vo.setPurchase(toLong(map.get("purchase")));
        vo.setStatus(toInteger(map.get("status")));
        vo.setTeaName((String) map.get("teaName"));
        vo.setTypeName((String) map.get("typeName"));
        return vo;
    }

    private static Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
