package com.company.training.modules.practice.service;

import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.modules.practice.vo.StudentPracticeVO;
import java.util.List;

public interface StudentPracticeService {
    List<StudentPracticeVO> getStudentPracticesByPracticeId(Long practiceId);

    List<StudentPractice> getStudentPracticesByStudentId(Long studentId);

    boolean saveStudentPractice(StudentPractice studentPractice);

    boolean updateStudentPractice(StudentPractice studentPractice);

    boolean deleteStudentPractice(Long id);

    boolean deleteByStudentAndPractice(Long studentId, Long practiceId);

    StudentPractice getStudentPracticeByStudentAndPractice(Long studentId, Long practiceId);

    StudentPractice getStudentPracticeById(Long id);

    boolean isStudentEnrolledInPractice(Long studentId, Long practiceId);
}