package com.company.training.modules.learning.service;

import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.vo.CheckinCalendarVO;

import java.time.LocalDate;
import java.time.YearMonth;

public interface CheckinService {
    // 签到
    CheckinResultDTO checkin(Long stuId);
    // 标记签到
    boolean markBit(Long stuId, LocalDate day);
    // 判断是否签到
    boolean checked(Long stuId, LocalDate day);
    // 清除签到记录
    void clearBit(Long stuId, LocalDate day);
    // 生成 Redis Bitmap key
    String key(Long stuId, LocalDate day);
    // 7 位打卡串，按本周实时计算（周一为下标 0）
    String weekClock(Long stuId, LocalDate today);
    // 生成打卡日历
    CheckinCalendarVO calendar(Long stuId, YearMonth month);
    // 当前连续签到天数；今天未签时从昨天开始算
    int streak(Long stuId);
    // 判断是否可以签到
    boolean canCheckinToday(Long stuId);
    // 运维：按 student_clock 重建某月 Bitmap，返回写入的打卡记录数
    int rebuild(YearMonth month);

    // -------------------- Controller 用例 --------------------

    CheckinResultDTO checkinForCurrentStudent();

    CheckinCalendarVO calendarForCurrentStudent(String month);

    int streakForCurrentStudent();

    int rebuildForCurrentTeacher(String month);
}
