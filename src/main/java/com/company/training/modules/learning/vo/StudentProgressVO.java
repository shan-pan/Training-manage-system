package com.company.training.modules.learning.vo;

import lombok.Data;

@Data
public class StudentProgressVO {
    private Long stuId;
    private String stuName;
    private Integer totalChapters;
    private Integer completedChapters;
    /** 0-100 */
    private Double progress;
    /** 已学习时长（秒） */
    private Long studyTime;
}
