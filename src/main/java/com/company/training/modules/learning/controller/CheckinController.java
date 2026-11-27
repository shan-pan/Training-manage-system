package com.company.training.modules.learning.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.learning.vo.CheckinCalendarVO;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * 提供学生签到接口
 */
@Slf4j
@RestController
@RequestMapping("/api/student/checkin")
public class CheckinController {

    private final CheckinService checkinService;
    private final AuthUtil authUtil;

    public CheckinController(CheckinService checkinService, AuthUtil authUtil) {
        this.checkinService = checkinService;
        this.authUtil = authUtil;
    }

    /** 今日签到（Redis Bitmap 原子幂等 + DB 审计） */
    @PostMapping
    public Result<CheckinResultDTO> checkin(HttpServletRequest request) {
        return Result.success(checkinService.checkin(authUtil.currentStudentId(request)));
    }

    /** 月历：已签到日期、连续天数、今天是否已签 */
    @GetMapping("/calendar")
    public Result<CheckinCalendarVO> calendar(@RequestParam(required = false) String month,
                                              HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        YearMonth yearMonth = parseMonth(month);
        return Result.success(checkinService.calendar(stuId, yearMonth));
    }

    /** 当前连续签到天数 */
    @GetMapping("/streak")
    public Result<Integer> streak(HttpServletRequest request) {
        return Result.success(checkinService.streak(authUtil.currentStudentId(request)));
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            log.warn("日期参数格式错误: month={}, message={}", month, e.getMessage());
            throw new BusinessException(400, "month 格式应为 YYYY-MM");
        }
    }
}
