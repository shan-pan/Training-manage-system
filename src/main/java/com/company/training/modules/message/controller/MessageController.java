package com.company.training.modules.message.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.auth.entity.User;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.message.service.MessageService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 提供站内消息接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final MessageService messageService;
    private final AuthUtil authUtil;

    public MessageController(MessageService messageService, AuthUtil authUtil) {
        this.messageService = messageService;
        this.authUtil = authUtil;
    }

    /** 当前登录人消息分页（学生/教师自动识别） */
    @GetMapping("/list")
    public Result<PageInfo<MessageSystem>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Identity identity = identity(request);
        PageHelper.startPage(pageNum, pageSize);
        List<MessageSystem> list = messageService.page(identity.stuId(), identity.teaId(), type, status);
        return Result.success(new PageInfo<>(list));
    }

    /** 未读数（顶栏红点） */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(HttpServletRequest request) {
        Identity identity = identity(request);
        return Result.success(messageService.unreadCount(identity.stuId(), identity.teaId()));
    }

    /** 各类型未读数 */
    @GetMapping("/summary")
    public Result<List<Map<String, Object>>> summary(HttpServletRequest request) {
        Identity identity = identity(request);
        return Result.success(messageService.summary(identity.stuId(), identity.teaId()));
    }

    @PutMapping("/{id}/read")
    public Result<Boolean> read(@PathVariable Long id, HttpServletRequest request) {
        Identity identity = identity(request);
        return Result.success(messageService.markRead(id, identity.stuId(), identity.teaId()) > 0);
    }

    @PutMapping("/read-all")
    public Result<Integer> readAll(HttpServletRequest request) {
        Identity identity = identity(request);
        return Result.success(messageService.markAllRead(identity.stuId(), identity.teaId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id, HttpServletRequest request) {
        Identity identity = identity(request);
        return Result.success(messageService.delete(id, identity.stuId(), identity.teaId()) > 0);
    }

    private Identity identity(HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        if (user.getRole() != null && user.getRole() == 1) {
            return new Identity(authUtil.currentStudentId(request), null);
        }
        if (user.getRole() != null && user.getRole() == 0) {
            return new Identity(null, authUtil.currentTeacherId(request));
        }
        throw new BusinessException(403, "当前账号不支持消息中心");
    }

    private record Identity(Long stuId, Long teaId) {
    }
}
