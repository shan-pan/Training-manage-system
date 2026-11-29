package com.company.training.modules.learning.service;

import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.learning.vo.ChapterProgressVO;
import com.company.training.modules.learning.vo.CourseProgressVO;
import com.company.training.modules.learning.vo.StudentProgressVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.learning.mapper.ProgressMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface ProgressService {
    // 当前学生更新进度
    boolean updateProgressForCurrentStudent(ProgressUpdateDTO dto);
    // 获取课程进度
    List<CourseProgressVO> getCourseProgressByStudent(Long stuId);
    // 获取章节进度
    List<ChapterProgressVO> getChapterProgress(Long stuId, Long couId);
    // 获取学生课程进度
    List<StudentProgressVO> getStudentProgressByCourse(Long couId, Long classId);
    // 填充课程进度
    void fillProgress(CourseProgressVO item);
    // 四舍五入
    double round(double value);
}