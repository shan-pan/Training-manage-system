package com.company.training.modules.message.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.message.dto.MessageQueryDTO;
import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.message.vo.MessageSummaryVO;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供站内消息接口。
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** 当前登录人消息分页（学生/教师自动识别） */
    @GetMapping("/list")
    public Result<PageInfo<MessageSystem>> list(MessageQueryDTO query) {
        return Result.success(messageService.pageForCurrentUser(
                query.getPageNum(), query.getPageSize(), query.getType(), query.getStatus()));
    }

    /** 未读数（顶栏红点） */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        return Result.success(messageService.unreadCountForCurrentUser());
    }

    /** 各类型未读数 */
    @GetMapping("/summary")
    public Result<List<MessageSummaryVO>> summary() {
        return Result.success(messageService.summaryForCurrentUser());
    }

    @PutMapping("/{id}/read")
    public Result<Boolean> read(@PathVariable Long id) {
        return Result.success(messageService.markReadForCurrentUser(id));
    }

    @PutMapping("/read-all")
    public Result<Integer> readAll() {
        return Result.success(messageService.markAllReadForCurrentUser());
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(messageService.deleteForCurrentUser(id));
    }
}
