package com.company.training.modules.practice.service;

import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.practice.vo.PracticeVO;
import java.util.List;

public interface PracticeService {
    List<Practice> getPracticeList(Long courseId);

    boolean savePractice(Practice practice);

    boolean updatePractice(Practice practice);

    boolean deletePractice(Long id);

    boolean batchSavePractices(List<Practice> practices);

    Course getCourseInfo(Long courseId);

    Practice getPracticeById(Long id);

    List<PracticeVO> getAllPractices();

    List<PracticeVO> getPracticesByTeacherId(Long teacherId);
}