package com.company.training.modules.learning.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.interaction.mapper.StudentCourseCollectionMapper;
import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.modules.learning.entity.TodaySituation;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.mapper.StudentClockMapper;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.learning.vo.ScoreSummaryVO;
import com.company.training.modules.learning.vo.StudentOverviewVO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.learning.mapper.StudentScoreDetailMapper;
import com.company.training.modules.learning.mapper.TodaySituationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 积分体系唯一入口：所有加分/扣分都必须经过这里，
 * 保证 student.stu_score、student_score_detail、today_situation 三处一致。
 */
@Slf4j
@Service
public class ScoreServiceImpl implements ScoreService {

    private static final int TEXT_MAX = 50;

    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private StudentScoreDetailMapper detailMapper;
    @Autowired
    private TodaySituationMapper situationMapper;
    @Autowired
    private StudentClassMapper studentClassMapper;
    @Autowired
    private StudentCourseCollectionMapper collectionMapper;
    @Autowired
    private StudentClockMapper clockMapper;
    @Autowired
    private AuthUtil authUtil;
    /**
     * 发放/扣减积分，并写明细与每日汇总。
     *
     * @param points 正数增加，负数扣减
     * @return 变动后的最新积分
     */
    @Transactional
    public long award(Long stuId, long points, String way, String detail, LocalDate date) {
        if (stuId == null) {
            throw new BusinessException(400, "学生ID不能为空");
        }
        if (points == 0) {
            return getScore(stuId);
        }

        int affected;
        if (points > 0) {
            affected = studentMapper.addScore(stuId, points);
        } else {
            affected = studentMapper.deductScore(stuId, -points);
        }
        if (affected == 0) {
            log.warn("积分变动失败: stuId={}, points={}, reason={}",
                    stuId, points, points > 0 ? "学生不存在" : "积分不足");
            throw new BusinessException(400, points > 0 ? "学生不存在" : "积分不足");
        }

        StudentScoreDetail record = new StudentScoreDetail();
        record.setStuId(stuId);
        record.setWay(truncate(way));
        record.setDetail(truncate(detail));
        record.setPoints(points);
        detailMapper.insert(record);

        // 存量 today_situation.time 是 UTC 零点时间戳，这里保持一致
        long dayEpoch = (date != null ? date : LocalDate.now())
                .atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        situationMapper.addDaily(stuId, dayEpoch, points);

        long newScore = getScore(stuId);
        log.info("积分变动: stuId={}, points={}, way={}, newScore={}", stuId, points, way, newScore);
        return newScore;
    }

    public long award(Long stuId, long points, String way, String detail) {
        return award(stuId, points, way, detail, LocalDate.now());
    }

    public long getScore(Long stuId) {
        Long score = studentMapper.selectScore(stuId);
        return score == null ? 0L : score;
    }

    /** 个人中心积分卡片：总积分 / 今日净变动 / 本周净变动 */
    public ScoreSummaryVO summary(Long stuId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime weekStart = today.with(DayOfWeek.MONDAY).atStartOfDay();

        ScoreSummaryVO summary = new ScoreSummaryVO();
        summary.setTotal(getScore(stuId));
        summary.setToday(zero(detailMapper.sumPointsSince(stuId, todayStart)));
        summary.setWeek(zero(detailMapper.sumPointsSince(stuId, weekStart)));
        return summary;
    }

    @Override
    public PageInfo<StudentScoreDetail> scoreDetailsForCurrentStudent(Integer pageNum, Integer pageSize) {
        Long stuId = authUtil.currentStudentId();
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : pageSize;
        PageHelper.startPage(safePageNum, safePageSize);
        List<StudentScoreDetail> list = detailMapper.selectPageByStuId(stuId);
        return new PageInfo<>(list);
    }

    @Override
    public ScoreSummaryVO summaryForCurrentStudent() {
        return summary(authUtil.currentStudentId());
    }

    @Override
    public List<TodaySituation> situationForCurrentStudent(String from, String to) {
        Long stuId = authUtil.currentStudentId();
        LocalDate end = parseDate(to, LocalDate.now());
        LocalDate start = parseDate(from, end.minusDays(29));
        if (start.isAfter(end)) {
            throw new BusinessException(400, "from 不能晚于 to");
        }
        long fromEpoch = start.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        long toEpoch = end.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        return situationMapper.selectRange(stuId, fromEpoch, toEpoch);
    }

    @Override
    public StudentOverviewVO overviewForCurrentStudent() {
        Long stuId = authUtil.currentStudentId();
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }

        StudentOverviewVO overview = new StudentOverviewVO();
        overview.setScore(student.getStuScore() == null ? 0L : student.getStuScore());
        overview.setStudyMinutes(student.getStuStudyTime() == null ? 0L : student.getStuStudyTime());
        overview.setStudySeconds(student.getStudySeconds() == null ? 0L : student.getStudySeconds());
        overview.setClassCount(studentClassMapper.findClassesByStudentId(stuId).size());
        overview.setCollectionCount(collectionMapper.countByStuId(stuId));
        overview.setCheckinStreak(streak(stuId));
        return overview;
    }

    /**
     * 连续签到天数：以 student_clock 审计表为准，直接走 mapper，
     * 避免 ScoreService ↔ CheckinService 的循环依赖。今天未签时从昨天开始算。
     */
    private int streak(Long stuId) {
        LocalDate today = LocalDate.now();
        // 多取一天，保证从昨天开始算时也不丢数据
        Set<LocalDate> dates = new HashSet<>(
                clockMapper.selectDatesBetween(stuId, today.minusDays(366), today));
        LocalDate day = dates.contains(today) ? today : today.minusDays(1);
        int count = 0;
        while (count < 366 && dates.contains(day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }

    private LocalDate parseDate(String value, LocalDate defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            log.warn("日期参数格式错误: value={}, message={}", value, e.getMessage());
            throw new BusinessException(400, "日期格式应为 YYYY-MM-DD");
        }
    }

    public long zero(Long value) {
        return value == null ? 0L : value;
    }

    public String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= TEXT_MAX ? value : value.substring(0, TEXT_MAX);
    }
}

