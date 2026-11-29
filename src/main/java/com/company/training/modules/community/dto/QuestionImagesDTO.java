package com.company.training.modules.community.dto;

import lombok.Data;

import java.util.List;

/**
 * 问题图片追加请求。
 */
@Data
public class QuestionImagesDTO {

    private List<String> urls;

    private String url;
}
