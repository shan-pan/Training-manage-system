package com.company.training.modules.moderation.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.moderation.dto.ViolationQueryDTO;
import com.company.training.modules.moderation.entity.ContextViolation;
import com.company.training.modules.moderation.entity.ImageViolation;
import com.company.training.modules.moderation.service.ViolationService;
import com.company.training.modules.moderation.vo.ViolationHandleVO;
import com.company.training.modules.moderation.vo.ViolationSummaryVO;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内容风控记录（context_violations / image_violations / user_violations）。
 */
@RestController
@RequestMapping("/api/admin/violations")
public class ViolationAdminController {

    @Autowired
    private ViolationService violationService;

    @GetMapping("/context")
    public Result<PageInfo<ContextViolation>> context(ViolationQueryDTO query) {
        return Result.success(violationService.contextPage(query));
    }

    @GetMapping("/image")
    public Result<PageInfo<ImageViolation>> image(ViolationQueryDTO query) {
        return Result.success(violationService.imagePage(query));
    }

    @GetMapping("/summary")
    public Result<ViolationSummaryVO> summary() {
        return Result.success(violationService.summary());
    }

    /**
     * 处置违规记录：逻辑删除违规记录、累加用户违规次数、给作者发通知。
     * type = context | image
     */
    @PutMapping("/{type}/{id}/handle")
    public Result<ViolationHandleVO> handle(@PathVariable String type,
                                            @PathVariable Long id) {
        return Result.success(violationService.handle(type, id));
    }
}
