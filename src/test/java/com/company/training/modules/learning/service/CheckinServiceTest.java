package com.company.training.modules.learning.service;

import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.learning.mapper.StudentClockMapper;
import com.company.training.modules.learning.service.impl.CheckinServiceImpl;
import com.company.training.modules.student.mapper.StudentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckinServiceTest {

    @Mock
    private StringRedisTemplate redis;
    @Mock
    private DefaultRedisScript<Long> checkinScript;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private StudentClockMapper clockMapper;
    @Mock
    private ScoreService scoreService;
    @Mock
    private ValueOperations<String, String> valueOps;

    @InjectMocks
    private CheckinServiceImpl checkinService;

    private Student student;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(checkinService, "keyPrefix", "training:checkin:stu:");
        ReflectionTestUtils.setField(checkinService, "ttlDays", 400L);
        ReflectionTestUtils.setField(checkinService, "redisFallback", true);

        student = new Student();
        student.setId(1002L);
        student.setStuScore(100L);
        when(studentMapper.selectByPrimaryKey(1002L)).thenReturn(student);
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.getBit(anyString(), anyLong())).thenReturn(false);
    }

    @Test
    void firstCheckinAwardsPointsAndWritesAuditRow() {
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(0L);
        when(clockMapper.insertIgnore(eq(1002L), any(LocalDate.class), anyInt(), any(LocalDateTime.class)))
                .thenReturn(1);
        when(scoreService.award(eq(1002L), eq(10L), eq("打卡"), anyString(), any(LocalDate.class)))
                .thenReturn(110L);

        CheckinResultDTO result = checkinService.checkin(1002L);

        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("签到成功"));
        verify(clockMapper).insertIgnore(eq(1002L), any(LocalDate.class), anyInt(), any(LocalDateTime.class));
        verify(scoreService).award(eq(1002L), eq(10L), eq("打卡"), anyString(), any(LocalDate.class));
    }

    @Test
    void secondCheckinInSameDayIsRejectedWithoutWritingAuditRow() {
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(1L);
        when(scoreService.getScore(1002L)).thenReturn(110L);

        CheckinResultDTO result = checkinService.checkin(1002L);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("今日已签到"));
        verify(clockMapper, never()).insertIgnore(any(), any(), any(), any());
        verify(scoreService, never()).award(any(), anyLong(), anyString(), anyString(), any(LocalDate.class));
    }

    @Test
    void redisFailureFallsBackToDatabase() {
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class)))
                .thenThrow(new RedisConnectionFailureException("redis down"));
        when(clockMapper.selectDatesBetween(eq(1002L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(clockMapper.insertIgnore(eq(1002L), any(LocalDate.class), anyInt(), any(LocalDateTime.class)))
                .thenReturn(1);
        when(scoreService.award(eq(1002L), eq(10L), eq("打卡"), anyString(), any(LocalDate.class)))
                .thenReturn(110L);

        CheckinResultDTO result = checkinService.checkin(1002L);

        assertTrue(result.isSuccess());
        verify(clockMapper).selectDatesBetween(eq(1002L), any(LocalDate.class), any(LocalDate.class));
    }
}
