package com.company.training.modules.learning.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.modules.learning.entity.TodaySituation;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.learning.vo.ScoreSummaryVO;
import com.company.training.modules.learning.vo.StudentOverviewVO;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供学生积分/学习概览接口。
 */
@RestController
@RequestMapping("/api/student")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    /** 积分明细（个人中心新 Tab） */
    @GetMapping("/score/details")
    public Result<PageInfo<StudentScoreDetail>> scoreDetails(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(scoreService.scoreDetailsForCurrentStudent(pageNum, pageSize));
    }

    /** 积分卡片：总积分 / 今日净变动 / 本周净变动 */
    @GetMapping("/score/summary")
    public Result<ScoreSummaryVO> scoreSummary() {
        return Result.success(scoreService.summaryForCurrentStudent());
    }

    /** 每日积分趋势 */
    @GetMapping("/situation")
    public Result<List<TodaySituation>> situation(@RequestParam(required = false) String from,
                                                  @RequestParam(required = false) String to) {
        return Result.success(scoreService.situationForCurrentStudent(from, to));
    }

    /** 学生首页/个人中心一次拉取 */
    @GetMapping("/overview")
    public Result<StudentOverviewVO> overview() {
        return Result.success(scoreService.overviewForCurrentStudent());
    }
}
