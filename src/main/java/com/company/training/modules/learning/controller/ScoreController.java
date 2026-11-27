package com.company.training.modules.learning.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.modules.learning.entity.TodaySituation;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.interaction.mapper.StudentCourseCollectionMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.learning.mapper.StudentScoreDetailMapper;
import com.company.training.modules.learning.mapper.TodaySituationMapper;
import com.company.training.modules.learning.service.ScoreService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 提供学生积分/学习概览接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student")
public class ScoreController {

    private final AuthUtil authUtil;
    private final ScoreService scoreService;
    private final CheckinService checkinService;
    private final StudentMapper studentMapper;
    private final StudentScoreDetailMapper detailMapper;
    private final TodaySituationMapper situationMapper;
    private final StudentClassMapper studentClassMapper;
    private final StudentCourseCollectionMapper collectionMapper;

    public ScoreController(AuthUtil authUtil,
                           ScoreService scoreService,
                           CheckinService checkinService,
                           StudentMapper studentMapper,
                           StudentScoreDetailMapper detailMapper,
                           TodaySituationMapper situationMapper,
                           StudentClassMapper studentClassMapper,
                           StudentCourseCollectionMapper collectionMapper) {
        this.authUtil = authUtil;
        this.scoreService = scoreService;
        this.checkinService = checkinService;
        this.studentMapper = studentMapper;
        this.detailMapper = detailMapper;
        this.situationMapper = situationMapper;
        this.studentClassMapper = studentClassMapper;
        this.collectionMapper = collectionMapper;
    }

    /** 积分明细（个人中心新 Tab） */
    @GetMapping("/score/details")
    public Result<PageInfo<StudentScoreDetail>> scoreDetails(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        PageHelper.startPage(pageNum, pageSize);
        List<StudentScoreDetail> list = detailMapper.selectPageByStuId(stuId);
        return Result.success(new PageInfo<>(list));
    }

    /** 积分卡片：总积分 / 今日净变动 / 本周净变动 */
    @GetMapping("/score/summary")
    public Result<Map<String, Object>> scoreSummary(HttpServletRequest request) {
        return Result.success(scoreService.summary(authUtil.currentStudentId(request)));
    }

    /** 每日积分趋势 */
    @GetMapping("/situation")
    public Result<List<TodaySituation>> situation(@RequestParam(required = false) String from,
                                                  @RequestParam(required = false) String to,
                                                  HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        LocalDate end = parseDate(to, LocalDate.now());
        LocalDate start = parseDate(from, end.minusDays(29));
        if (start.isAfter(end)) {
            throw new BusinessException(400, "from 不能晚于 to");
        }
        long fromEpoch = start.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        long toEpoch = end.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        return Result.success(situationMapper.selectRange(stuId, fromEpoch, toEpoch));
    }

    /** 学生首页/个人中心一次拉取 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("score", student.getStuScore() == null ? 0L : student.getStuScore());
        data.put("studyMinutes", student.getStuStudyTime() == null ? 0L : student.getStuStudyTime());
        data.put("studySeconds", student.getStudySeconds() == null ? 0L : student.getStudySeconds());
        data.put("classCount", studentClassMapper.findClassesByStudentId(stuId).size());
        data.put("collectionCount", collectionMapper.countByStuId(stuId));
        data.put("checkinStreak", checkinService.streak(stuId));
        return Result.success(data);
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
}
