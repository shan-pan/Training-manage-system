package com.company.training.modules.dashboard.vo;

import lombok.Data;

import java.util.Date;

/**
 * 最新课程
 */
@Data
public class LatestCourseVO {

    private Long id;

    /** 课程名称 */
    private String couName;

    /** 课程封面 */
    private String couPic;

    /** 课程价格（单位：元） */
    private Long couPrice;

    /** 创建时间 */
    private Date createTime;

    /** 授课教师名称 */
    private String teaName;

    /** 授课教师头像 */
    private String teaPic;
}
