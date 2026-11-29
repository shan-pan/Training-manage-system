package com.company.training.modules.moderation.dto;

import lombok.Data;

/**
 * 违规记录分页查询参数。
 */
@Data
public class ViolationQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 20;

    private Integer role;

    private Integer conclusionType;
}
