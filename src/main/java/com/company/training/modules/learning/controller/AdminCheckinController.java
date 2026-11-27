package com.company.training.modules.learning.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.service.CheckinService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * 运维接口：按 student_clock 重建 Redis Bitmap。
 * 权限：教师 token / 管理员白名单。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/checkin")
public class AdminCheckinController {

    private final CheckinService checkinService;
    private final AuthUtil authUtil;

    public AdminCheckinController(CheckinService checkinService, AuthUtil authUtil) {
        this.checkinService = checkinService;
        this.authUtil = authUtil;
    }

    @PostMapping("/rebuild")
    public Result<Integer> rebuild(@RequestParam(required = false) String month,
                                   HttpServletRequest request) {
        authUtil.requireTeacher(request);
        YearMonth yearMonth;
        try {
            yearMonth = (month == null || month.isBlank()) ? YearMonth.now() : YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            log.warn("日期参数格式错误: month={}, message={}", month, e.getMessage());
            throw new BusinessException(400, "month 格式应为 YYYY-MM");
        }
        return Result.success(checkinService.rebuild(yearMonth));
    }
}
