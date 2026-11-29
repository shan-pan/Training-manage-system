package com.company.training.modules.community.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量采纳问题请求。
 */
@Data
public class BatchAdoptDTO {

    private List<Long> ids;
}
