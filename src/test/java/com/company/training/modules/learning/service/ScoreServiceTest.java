package com.company.training.modules.learning.service;

import com.company.training.modules.learning.entity.StudentScoreDetail;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.learning.mapper.StudentScoreDetailMapper;
import com.company.training.modules.learning.mapper.TodaySituationMapper;
import com.company.training.modules.learning.service.impl.ScoreServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

    @Mock
    private StudentMapper studentMapper;
    @Mock
    private StudentScoreDetailMapper detailMapper;
    @Mock
    private TodaySituationMapper situationMapper;
    @InjectMocks
    private ScoreServiceImpl scoreService;

    @Test
    void positiveAwardWritesScoreDetailAndDailySummary() {
        when(studentMapper.addScore(1002L, 10L)).thenReturn(1);
        when(studentMapper.selectScore(1002L)).thenReturn(110L);

        LocalDate day = LocalDate.of(2026, 11, 24);
        long score = scoreService.award(1002L, 10, "打卡", "每日签到 +10", day);

        assertEquals(110L, score);

        ArgumentCaptor<StudentScoreDetail> detail = ArgumentCaptor.forClass(StudentScoreDetail.class);
        verify(detailMapper).insert(detail.capture());
        assertEquals(1002L, detail.getValue().getStuId());
        assertEquals("打卡", detail.getValue().getWay());
        assertEquals(10L, detail.getValue().getPoints());

        long expectedEpoch = day.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        verify(situationMapper).addDaily(eq(1002L), eq(expectedEpoch), eq(10L));
    }

    @Test
    void negativeAwardFailsWhenPointsAreInsufficient() {
        when(studentMapper.deductScore(1002L, 50L)).thenReturn(0);

        assertThrows(BusinessException.class,
                () -> scoreService.award(1002L, -50, "消费", "购买课程"));

        verifyNoInteractions(detailMapper, situationMapper);
    }

    @Test
    void summaryUsesStudentScoreAndDetailSums() {
        when(studentMapper.selectScore(1002L)).thenReturn(300L);
        when(detailMapper.sumPointsSince(eq(1002L), org.mockito.ArgumentMatchers.any())).thenReturn(15L);

        var summary = scoreService.summary(1002L);

        assertEquals(300L, summary.get("total"));
        assertEquals(15L, summary.get("today"));
        assertEquals(15L, summary.get("week"));
    }
}
