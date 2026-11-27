package com.company.training.modules.moderation.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.moderation.entity.ContextViolation;
import com.company.training.modules.moderation.entity.ImageViolation;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.moderation.mapper.ViolationMapper;
import com.company.training.modules.message.service.MessageService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 内容风控记录（context_violations / image_violations / user_violations）。
 * 当前没有管理员角色模型，沿用教师 token。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/violations")
public class ViolationAdminController {

    private final ViolationMapper violationMapper;
    private final MessageService messageService;
    private final AuthUtil authUtil;

    public ViolationAdminController(ViolationMapper violationMapper,
                                    MessageService messageService,
                                    AuthUtil authUtil) {
        this.violationMapper = violationMapper;
        this.messageService = messageService;
        this.authUtil = authUtil;
    }

    @GetMapping("/context")
    public Result<PageInfo<ContextViolation>> context(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer conclusionType,
            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        PageHelper.startPage(pageNum, pageSize);
        List<ContextViolation> list = violationMapper.selectContextPage(role, conclusionType);
        return Result.success(new PageInfo<>(list));
    }

    @GetMapping("/image")
    public Result<PageInfo<ImageViolation>> image(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer conclusionType,
            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        PageHelper.startPage(pageNum, pageSize);
        List<ImageViolation> list = violationMapper.selectImagePage(role, conclusionType);
        return Result.success(new PageInfo<>(list));
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(violationMapper.summary());
    }

    /**
     * 处置违规记录：逻辑删除违规记录、累加用户违规次数、给作者发通知。
     * type = context | image
     */
    @PutMapping("/{type}/{id}/handle")
    @Transactional
    public Result<Map<String, Object>> handle(@PathVariable String type,
                                              @PathVariable Long id,
                                              HttpServletRequest request) {
        authUtil.requireTeacher(request);

        Long uid;
        int affected;
        if ("context".equalsIgnoreCase(type)) {
            ContextViolation violation = violationMapper.selectContextById(id);
            if (violation == null) {
                throw new BusinessException(404, "文本违规记录不存在");
            }
            uid = violation.getUid();
            affected = violationMapper.logicalDeleteContext(id);
        } else if ("image".equalsIgnoreCase(type)) {
            ImageViolation violation = violationMapper.selectImageById(id);
            if (violation == null) {
                throw new BusinessException(404, "图片违规记录不存在");
            }
            uid = violation.getUid();
            affected = violationMapper.logicalDeleteImage(id);
        } else {
            throw new BusinessException(400, "type 只能为 context 或 image");
        }

        if (affected <= 0) {
            throw new BusinessException(404, "违规记录不存在");
        }
        violationMapper.insertUserViolation(uid);
        messageService.sendToUser(uid, 4, id, "你的内容因违规已被处理");
        log.info("处置违规内容: type={}, id={}, uid={}", type, id, uid);
        return Result.success(Map.of("handled", true, "uid", uid));
    }
}
