package com.company.training.modules.learning.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.dto.StudentCheckDateDTO;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.learning.vo.CheckinCalendarVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.mapper.StudentClockMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Redis Bitmap 签到：
 * key = training:checkin:stu:{stuId}:{yyyy-MM}，offset = dayOfMonth - 1。
 * student_clock 作为审计落库；Redis 不可用时可退化为 DB 判定。
 */
@Service
@Slf4j
public class CheckinServiceImpl implements CheckinService {

    private static final int POINTS = 10;

    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private DefaultRedisScript<Long> checkinScript;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private StudentClockMapper clockMapper;
    @Autowired
    private ScoreService scoreService;
    @Autowired
    private AuthUtil authUtil;

    @Value("${app.checkin.redis-key-prefix:training:checkin:stu:}")
    private String keyPrefix;

    @Value("${app.checkin.bitmap-ttl-days:400}")
    private long ttlDays;

    @Value("${app.checkin.redis-fallback:true}")
    private boolean redisFallback;

    @Transactional
    public CheckinResultDTO checkin(Long stuId) {
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }

        LocalDate today = LocalDate.now();
        boolean firstTime = markBit(stuId, today);
        if (!firstTime) {
            log.info("重复签到: stuId={}, date={}", stuId, today);
            return new CheckinResultDTO(false, "今日已签到",
                    scoreService.getScore(stuId), weekClock(stuId, today), today.toString());
        }

        try {
            int inserted = clockMapper.insertIgnore(
                    stuId, today, (int) (System.currentTimeMillis() / 1000), LocalDateTime.now());
            if (inserted == 0) {
                // Redis 与 DB 不一致（如 Redis 被重建），以 DB 为准
                return new CheckinResultDTO(false, "今日已签到",
                        scoreService.getScore(stuId), weekClock(stuId, today), today.toString());
            }
            long newScore = scoreService.award(stuId, POINTS, "打卡", "每日签到 +" + POINTS, today);
            log.info("签到成功: stuId={}, date={}, score={}", stuId, today, newScore);
            return new CheckinResultDTO(true, "签到成功！获得" + POINTS + "积分",
                    newScore, weekClock(stuId, today), today.toString());
        } catch (RuntimeException e) {
            // DB/积分失败则回滚 Redis 位，保持幂等
            clearBit(stuId, today);
            throw e;
        }
    }

    /** 返回 true 表示今天第一次签到 */
    public boolean markBit(Long stuId, LocalDate day) {
        try {
            Long old = redis.execute(checkinScript,
                    List.of(key(stuId, day)),
                    String.valueOf(day.getDayOfMonth() - 1),
                    String.valueOf(Duration.ofDays(ttlDays).getSeconds()));
            return old == null || old == 0L;
        } catch (DataAccessException e) {
            if (!redisFallback) {
                throw e;
            }
            log.warn("Redis 不可用，签到降级为 DB 判定: {}", e.getMessage());
            return clockMapper.selectDatesBetween(stuId, day, day).isEmpty();
        }
    }

    public boolean checked(Long stuId, LocalDate day) {
        try {
            Boolean bit = redis.opsForValue().getBit(key(stuId, day), day.getDayOfMonth() - 1L);
            return Boolean.TRUE.equals(bit);
        } catch (DataAccessException e) {
            return !clockMapper.selectDatesBetween(stuId, day, day).isEmpty();
        }
    }

    public void clearBit(Long stuId, LocalDate day) {
        try {
            redis.opsForValue().setBit(key(stuId, day), day.getDayOfMonth() - 1L, false);
        } catch (Exception e) {
            // Redis 不可用时无需回滚，记录回滚日志即可
            log.debug("Redis 回滚签到位失败: stuId={}, date={}", stuId, day, e);
        }
    }

    public String key(Long stuId, LocalDate day) {
        return keyPrefix + stuId + ":" + YearMonth.from(day);
    }

    /** 7 位打卡串，按本周实时计算（周一为下标 0） */
    public String weekClock(Long stuId, LocalDate today) {
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        StringBuilder sb = new StringBuilder("0000000");
        for (int i = 0; i < 7; i++) {
            if (checked(stuId, monday.plusDays(i))) {
                sb.setCharAt(i, '1');
            }
        }
        return sb.toString();
    }

    public CheckinCalendarVO calendar(Long stuId, YearMonth month) {
        List<String> dates = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            LocalDate day = month.atDay(d);
            if (!day.isAfter(today) && checked(stuId, day)) {
                dates.add(day.toString());
            }
        }
        return new CheckinCalendarVO(month.toString(), dates, streak(stuId), checked(stuId, today));
    }

    /** 当前连续签到天数；今天未签时从昨天开始算 */
    public int streak(Long stuId) {
        LocalDate day = LocalDate.now();
        if (!checked(stuId, day)) {
            day = day.minusDays(1);
        }
        int count = 0;
        while (count < 366 && checked(stuId, day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }

    public boolean canCheckinToday(Long stuId) {
        return !checked(stuId, LocalDate.now());
    }

    /** 按 student_clock 重建某月 Bitmap，返回写入的打卡记录数 */
    public int rebuild(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<StudentCheckDateDTO> rows = clockMapper.selectAllDatesBetween(from, to);

        Set<String> touchedKeys = new HashSet<>();
        for (StudentCheckDateDTO row : rows) {
            String key = keyPrefix + row.getStuId() + ":" + YearMonth.from(row.getCheckDate());
            redis.opsForValue().setBit(key, row.getCheckDate().getDayOfMonth() - 1L, true);
            touchedKeys.add(key);
        }
        for (String key : touchedKeys) {
            redis.expire(key, Duration.ofDays(ttlDays));
        }
        log.info("重建签到 Bitmap: month={}, records={}, keys={}", month, rows.size(), touchedKeys.size());
        return rows.size();
    }

    @Override
    public CheckinResultDTO checkinForCurrentStudent() {
        return checkin(authUtil.currentStudentId());
    }

    @Override
    public CheckinCalendarVO calendarForCurrentStudent(String month) {
        Long stuId = authUtil.currentStudentId();
        return calendar(stuId, parseMonth(month));
    }

    @Override
    public int streakForCurrentStudent() {
        return streak(authUtil.currentStudentId());
    }

    @Override
    public int rebuildForCurrentTeacher(String month) {
        authUtil.requireTeacher();
        return rebuild(parseMonth(month));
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