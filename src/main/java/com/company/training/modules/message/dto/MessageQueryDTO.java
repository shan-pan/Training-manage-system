package com.company.training.modules.message.dto;

import lombok.Data;

/**
 * 站内消息分页查询参数。
 */
@Data
public class MessageQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 20;

    private Integer type;

    private Integer status;
}
