package com.company.training.modules.practice.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.modules.practice.vo.StudentPracticeVO;
import com.company.training.modules.practice.mapper.StudentPracticeMapper;
import com.company.training.modules.practice.service.StudentPracticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class StudentPracticeServiceImpl implements StudentPracticeService {

    @Autowired
    private StudentPracticeMapper studentPracticeMapper;

    @Override
    public List<StudentPracticeVO> getStudentPracticesByPracticeId(Long practiceId) {
        return studentPracticeMapper.selectVOByPracticeId(practiceId);
    }

    @Override
    public List<StudentPractice> getStudentPracticesByStudentId(Long studentId) {
        return studentPracticeMapper.selectByStudentId(studentId);
    }

    @Override
    @Transactional
    public boolean saveStudentPractice(StudentPractice studentPractice) {
        if (studentPractice.getId() == null) {
            // 新增学生实践关联
            boolean success = studentPracticeMapper.insert(studentPractice) > 0;
            log.info("实践报名: studentId={}, practiceId={}",
                    studentPractice.getStuId(), studentPractice.getPraId());
            return success;
        } else {
            // 更新学生实践关联
            return studentPracticeMapper.updateByPrimaryKey(studentPractice) > 0;
        }
    }

    @Override
    @Transactional
    public boolean updateStudentPractice(StudentPractice studentPractice) {
        return studentPracticeMapper.updateByPrimaryKey(studentPractice) > 0;
    }

    @Override
    @Transactional
    public boolean deleteStudentPractice(Long id) {
        boolean success = studentPracticeMapper.deleteByPrimaryKey(id) > 0;
        log.info("删除实践报名: id={}, success={}", id, success);
        return success;
    }

    @Override
    @Transactional
    public boolean deleteByStudentAndPractice(Long studentId, Long practiceId) {
        boolean success = studentPracticeMapper.deleteByStudentAndPractice(studentId, practiceId) > 0;
        log.info("取消实践报名: studentId={}, practiceId={}, success={}", studentId, practiceId, success);
        return success;
    }

    @Override
    public StudentPractice getStudentPracticeByStudentAndPractice(Long studentId, Long practiceId) {
        return studentPracticeMapper.selectByStudentAndPractice(studentId, practiceId);
    }

    @Override
    public StudentPractice getStudentPracticeById(Long id) {
        return studentPracticeMapper.selectByPrimaryKey(id);
    }

    @Override
    public boolean isStudentEnrolledInPractice(Long studentId, Long practiceId) {
        StudentPractice studentPractice = studentPracticeMapper.selectByStudentAndPractice(studentId, practiceId);
        return studentPractice != null;
    }
}
