package com.company.training.modules.order.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

/**
 * 购物车列表中的单条课程记录。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartItemVO {

    /** 购物车记录ID */
    private Long cartId;

    /** 学生ID */
    private Long stuId;

    /** 课程ID */
    private Long couId;

    /** 加入购物车时间 */
    private LocalDateTime addTime;

    /** 课程名称 */
    private String couName;

    /** 课程封面 */
    private String couPic;

    /** 课程价格（单位：元） */
    private BigDecimal couPrice;

    /** 授课教师名称 */
    private String teaName;

    /** 课程简介 */
    private String couIntroduction;

    /** 课程分类名称 */
    private String typeName;

    /**
     * 将 MyBatis 返回的购物车记录 Map 转换为 VO。
     */
    public static CartItemVO fromMap(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        CartItemVO vo = new CartItemVO();
        vo.setCartId(toLong(map.get("cartId")));
        vo.setStuId(toLong(map.get("stuId")));
        vo.setCouId(toLong(map.get("couId")));
        vo.setAddTime(toLocalDateTime(map.get("addTime")));
        vo.setCouName((String) map.get("couName"));
        vo.setCouPic((String) map.get("couPic"));
        vo.setCouPrice(toBigDecimal(map.get("couPrice")));
        vo.setTeaName((String) map.get("teaName"));
        vo.setCouIntroduction((String) map.get("couIntroduction"));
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

    private static LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (value instanceof Date date) {
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        }
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.replace(' ', 'T'));
        } catch (Exception e) {
            return null;
        }
    }
}
