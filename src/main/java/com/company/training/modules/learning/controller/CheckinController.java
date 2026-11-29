package com.company.training.modules.learning.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.learning.vo.CheckinCalendarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供学生签到接口
 */
@RestController
@RequestMapping("/api/student/checkin")
public class CheckinController {

    @Autowired
    private CheckinService checkinService;

    /** 今日签到（Redis Bitmap 原子幂等 + DB 审计） */
    @PostMapping
    public Result<CheckinResultDTO> checkin() {
        return Result.success(checkinService.checkinForCurrentStudent());
    }

    /** 月历：已签到日期、连续天数、今天是否已签 */
    @GetMapping("/calendar")
    public Result<CheckinCalendarVO> calendar(@RequestParam(required = false) String month) {
        return Result.success(checkinService.calendarForCurrentStudent(month));
    }

    /** 当前连续签到天数 */
    @GetMapping("/streak")
    public Result<Integer> streak() {
        return Result.success(checkinService.streakForCurrentStudent());
    }
}
