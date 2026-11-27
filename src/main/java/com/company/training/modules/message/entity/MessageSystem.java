package com.company.training.modules.message.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageSystem {
    private Long id;
    /** 1 系统 2 订单 3 采纳 4-11 违规 */
    private Integer role;
    private Long relevancyId;
    /** 接收学生（student.id） */
    private Long stuId;
    /** 接收教师（teacher.id） */
    private Long teaId;
    private String content;
    /** 0 未读 1 已读 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
