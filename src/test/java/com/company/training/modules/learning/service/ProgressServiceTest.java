package com.company.training.modules.learning.service;

import com.company.training.common.util.AuthUtil;
import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.learning.mapper.ProgressMapper;
import com.company.training.modules.learning.service.impl.ProgressServiceImpl;
import com.company.training.modules.student.mapper.StudentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock
    private ProgressMapper progressMapper;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private ScoreService scoreService;
    @Mock
    private AuthUtil authUtil;
    @InjectMocks
    private ProgressServiceImpl progressService;

    @Test
    void studyTimeAccumulatesAndCompletedChapterAwardsOnce() {
        Student student = new Student();
        student.setId(1002L);
        when(authUtil.currentStudentId()).thenReturn(1002L);
        when(studentMapper.selectByPrimaryKey(1002L)).thenReturn(student);
        when(progressMapper.countChapterInCourse(7001L, 9012L)).thenReturn(1);
        when(progressMapper.upsertProgress(any(ProgressUpdateDTO.class))).thenReturn(1);
        when(progressMapper.markScoreAwarded(1002L, 7001L, 9012L)).thenReturn(1);
        when(scoreService.award(eq(1002L), eq(5L), eq("学习"), anyString(), any(LocalDate.class)))
                .thenReturn(105L);

        ProgressUpdateDTO dto = dto(120L, true);
        assertTrue(progressService.updateProgressForCurrentStudent(dto));

        verify(studentMapper).addStudySeconds(1002L, 120L);
        verify(scoreService).award(eq(1002L), eq(5L), eq("学习"),
                eq("完成章节：9012"), any(LocalDate.class));
    }

    @Test
    void repeatedCompletionDoesNotAwardAgain() {
        Student student = new Student();
        student.setId(1002L);
        when(authUtil.currentStudentId()).thenReturn(1002L);
        when(studentMapper.selectByPrimaryKey(1002L)).thenReturn(student);
        when(progressMapper.countChapterInCourse(7001L, 9012L)).thenReturn(1);
        when(progressMapper.upsertProgress(any(ProgressUpdateDTO.class))).thenReturn(1);
        when(progressMapper.markScoreAwarded(1002L, 7001L, 9012L)).thenReturn(0);

        assertTrue(progressService.updateProgressForCurrentStudent(dto(0L, true)));

        verify(scoreService, never()).award(eq(1002L), eq(5L), eq("学习"), anyString(), any(LocalDate.class));
    }

    private ProgressUpdateDTO dto(Long studyTime, boolean completed) {
        ProgressUpdateDTO dto = new ProgressUpdateDTO();
        dto.setCouId(7001L);
        dto.setChapterId(9012L);
        dto.setStudyTime(studyTime);
        dto.setCompleted(completed);
        return dto;
    }
}
