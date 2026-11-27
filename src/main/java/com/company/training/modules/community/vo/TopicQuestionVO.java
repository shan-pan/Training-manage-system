package com.company.training.modules.community.vo;

import com.company.training.modules.community.entity.TopicQuestion;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class TopicQuestionVO extends TopicQuestion {
    private String studentName;
    private Integer commentCount;
    private String className;
}
