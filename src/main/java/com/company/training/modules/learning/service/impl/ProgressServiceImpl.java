package com.company.training.modules.learning.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.learning.mapper.ProgressMapper;
import com.company.training.modules.learning.service.ProgressService;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.learning.vo.ChapterProgressVO;
import com.company.training.modules.learning.vo.CourseProgressVO;
import com.company.training.modules.learning.vo.StudentProgressVO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ProgressServiceImpl implements ProgressService {
    private static final long CHAPTER_COMPLETE_POINTS = 5L;

    @Autowired
    private ProgressMapper progressMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private ScoreService scoreService;
    @Autowired
    private AuthUtil authUtil;

    @Transactional
    public boolean updateProgressForCurrentStudent(ProgressUpdateDTO dto) {
        Long stuId = authUtil.currentStudentId();
        authUtil.requireCourseAccess(stuId, dto.getCouId());
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(403, "学生信息不存在");
        }
        dto.setStuId(student.getId());

        if (progressMapper.countChapterInCourse(dto.getCouId(), dto.getChapterId()) == 0) {
            log.warn("进度上报失败，章节不属于课程或已删除: stuId={}, courseId={}, chapterId={}",
                    student.getId(), dto.getCouId(), dto.getChapterId());
            throw new BusinessException("章节不属于该课程或已删除");
        }

        long studyTime = dto.getStudyTime() != null ? Math.max(0L, dto.getStudyTime()) : 0L;
        dto.setStudyTime(studyTime);

        boolean completed = Boolean.TRUE.equals(dto.getCompleted());
        if (!completed && dto.getMediaDuration() != null && dto.getMediaDuration() > 0
                && dto.getPosition() != null && dto.getPosition() >= dto.getMediaDuration()) {
            completed = true;
        }
        dto.setLearnedStatus(completed ? 1 : 0);

        boolean updated = progressMapper.upsertProgress(dto) > 0;

        // 学习时长按秒累计，分钟数由 SQL 派生
        if (updated && studyTime > 0) {
            studentMapper.addStudySeconds(student.getId(), studyTime);
        }

        // 章节完成积分只发一次：score_awarded 条件更新保证并发安全
        // 不依赖 upsert 的 affected rows（值未变化时 MySQL 可能返回 0）
        if (dto.getLearnedStatus() == 1) {
            int affected = progressMapper.markScoreAwarded(
                    student.getId(), dto.getCouId(), dto.getChapterId());
            if (affected > 0) {
                scoreService.award(student.getId(), CHAPTER_COMPLETE_POINTS, "学习",
                        "完成章节：" + dto.getChapterId(), LocalDate.now());
                log.info("章节完成: stuId={}, courseId={}, chapterId={}, points=+{}",
                        student.getId(), dto.getCouId(), dto.getChapterId(), CHAPTER_COMPLETE_POINTS);
            }
        }

        return updated;
    }

    public List<CourseProgressVO> getCourseProgressByStudent(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        List<CourseProgressVO> list = progressMapper.selectCourseProgressByStuId(stuId);
        list.forEach(this::fillProgress);
        return list;
    }

    public List<ChapterProgressVO> getChapterProgress(Long stuId, Long couId) {
        authUtil.requireSelfOrTeacher(stuId);
        return progressMapper.selectChapterProgress(stuId, couId);
    }

    public List<StudentProgressVO> getStudentProgressByCourse(Long couId, Long classId) {
        authUtil.requireTeacher();
        List<StudentProgressVO> list = progressMapper.selectStudentProgressByCourseId(couId, classId);
        for (StudentProgressVO item : list) {
            int total = item.getTotalChapters() != null ? item.getTotalChapters() : 0;
            int completed = item.getCompletedChapters() != null ? item.getCompletedChapters() : 0;
            item.setProgress(total > 0 ? round(completed * 100.0 / total) : 0.0);
        }
        return list;
    }

    public void fillProgress(CourseProgressVO item) {
        int total = item.getTotalChapters() != null ? item.getTotalChapters() : 0;
        int completed = item.getCompletedChapters() != null ? item.getCompletedChapters() : 0;
        item.setProgress(total > 0 ? round(completed * 100.0 / total) : 0.0);
    }

    public double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
