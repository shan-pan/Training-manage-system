package com.company.training.modules.moderation.service;

import com.company.training.modules.moderation.dto.ViolationQueryDTO;
import com.company.training.modules.moderation.entity.ContextViolation;
import com.company.training.modules.moderation.entity.ImageViolation;
import com.company.training.modules.moderation.vo.ViolationHandleVO;
import com.company.training.modules.moderation.vo.ViolationSummaryVO;
import com.github.pagehelper.PageInfo;

/**
 * 内容风控记录查询与处置。
 */
public interface ViolationService {

    PageInfo<ContextViolation> contextPage(ViolationQueryDTO query);

    PageInfo<ImageViolation> imagePage(ViolationQueryDTO query);

    ViolationSummaryVO summary();

    ViolationHandleVO handle(String type, Long id);
}
