package com.company.training.modules.learning.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.learning.mapper.StudentScoreDetailMapper;
import com.company.training.modules.learning.mapper.TodaySituationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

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
    public Map<String, Object> summary(Long stuId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime weekStart = today.with(DayOfWeek.MONDAY).atStartOfDay();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", getScore(stuId));
        summary.put("today", zero(detailMapper.sumPointsSince(stuId, todayStart)));
        summary.put("week", zero(detailMapper.sumPointsSince(stuId, weekStart)));
        return summary;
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

