package com.company.training.modules.learning.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProgressUpdateDTO {
    private Long stuId;

    @NotNull(message = "课程ID不能为空")
    private Long couId;

    @NotNull(message = "章节ID不能为空")
    private Long chapterId;

    /** 上一次播放位置（秒） */
    private Long position;

    /** 本次新增学习时长（秒） */
    private Long studyTime;

    /** 媒体总时长（秒） */
    private Long mediaDuration;

    /** 前端显式标记完成 */
    private Boolean completed;

    /** 由服务端计算：0 学习中，1 已完成 */
    private Integer learnedStatus;
}
