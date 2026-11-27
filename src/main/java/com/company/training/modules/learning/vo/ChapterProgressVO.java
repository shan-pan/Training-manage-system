package com.company.training.modules.learning.vo;

import lombok.Data;

@Data
public class ChapterProgressVO {
    private Long chapterId;
    private Integer learnedStatus;
    private Long learnedDuration;
    private Long positioning;
}
