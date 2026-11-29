package com.company.training.modules.dashboard.vo;

import lombok.Data;

import java.util.Date;

/**
 * 最新评论
 */
@Data
public class LatestCommentVO {

    private Long id;

    /** 评论内容 */
    private String content;

    /** 评论时间 */
    private Date createTime;

    /** 所属资讯标题 */
    private String infoTitle;

    /** 所属资讯ID */
    private Long infoId;

    /** 评论人名称（学生 / 教师 / 其他用户） */
    private String studentName;

    /** 评论人头像 */
    private String stuPic;
}
