package com.company.training.modules.learning.service;

import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.modules.learning.entity.TodaySituation;
import com.company.training.modules.learning.vo.ScoreSummaryVO;
import com.company.training.modules.learning.vo.StudentOverviewVO;
import com.github.pagehelper.PageInfo;

import java.time.LocalDate;
import java.util.List;

public interface ScoreService {
    long award(Long stuId, long points, String way, String detail, LocalDate date);
    long award(Long stuId, long points, String way, String detail);
    long getScore(Long stuId);
    ScoreSummaryVO summary(Long stuId);
    long zero(Long value);
    String truncate(String value);

    // -------------------- Controller 用例：当前学生 --------------------

    /** 当前学生积分明细 */
    PageInfo<StudentScoreDetail> scoreDetailsForCurrentStudent(Integer pageNum, Integer pageSize);

    /** 当前学生积分卡片 */
    ScoreSummaryVO summaryForCurrentStudent();

    /** 当前学生每日积分趋势 */
    List<TodaySituation> situationForCurrentStudent(String from, String to);

    /** 当前学生首页/个人中心概览 */
    StudentOverviewVO overviewForCurrentStudent();
}
