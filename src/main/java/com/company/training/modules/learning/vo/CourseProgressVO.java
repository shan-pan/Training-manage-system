package com.company.training.modules.learning.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CourseProgressVO {
    private Long couId;
    private String couName;
    private Integer totalChapters;
    private Integer completedChapters;
    /** 0-100 */
    private Double progress;
    /** 已学习时长（秒） */
    private Long studyTime;
    private LocalDateTime lastStudyTime;
}
