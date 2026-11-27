package com.company.training.modules.practice.mapper;

import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.modules.practice.vo.StudentPracticeVO;
import java.util.List;

public interface StudentPracticeMapper {
    int deleteByPrimaryKey(Long id);

    int insert(StudentPractice record);

    StudentPractice selectByPrimaryKey(Long id);

    int updateByPrimaryKey(StudentPractice record);

    List<StudentPractice> selectByPracticeId(Long practiceId);

    List<StudentPracticeVO> selectVOByPracticeId(Long practiceId);

    List<StudentPractice> selectByStudentId(Long studentId);

    int deleteByPracticeId(Long practiceId);

    int deleteByStudentAndPractice(Long studentId, Long practiceId);

    StudentPractice selectByStudentAndPractice(Long studentId, Long practiceId);
}