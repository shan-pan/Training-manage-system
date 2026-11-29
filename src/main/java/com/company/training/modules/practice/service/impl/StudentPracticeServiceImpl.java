package com.company.training.modules.practice.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.practice.entity.StudentPractice;
import com.company.training.modules.practice.vo.StudentPracticeVO;
import com.company.training.modules.practice.mapper.StudentPracticeMapper;
import com.company.training.modules.practice.service.PracticeService;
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

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public List<StudentPracticeVO> getStudentPracticesByPracticeId(Long practiceId) {
        authUtil.requireTeacher();
        return studentPracticeMapper.selectVOByPracticeId(practiceId);
    }

    @Override
    public List<StudentPractice> getStudentPracticesByStudentId(Long studentId) {
        authUtil.requireSelfOrTeacher(studentId);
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
        authUtil.requireSelfOrTeacher(studentId);
        boolean success = studentPracticeMapper.deleteByStudentAndPractice(studentId, practiceId) > 0;
        log.info("取消实践报名: studentId={}, practiceId={}, success={}", studentId, practiceId, success);
        return success;
    }

    @Override
    public StudentPractice getStudentPracticeByStudentAndPractice(Long studentId, Long practiceId) {
        authUtil.requireSelfOrTeacher(studentId);
        return studentPracticeMapper.selectByStudentAndPractice(studentId, practiceId);
    }

    @Override
    public StudentPractice getStudentPracticeById(Long id) {
        return studentPracticeMapper.selectByPrimaryKey(id);
    }

    @Override
    public boolean isStudentEnrolledInPractice(Long studentId, Long practiceId) {
        authUtil.requireSelfOrTeacher(studentId);
        StudentPractice studentPractice = studentPracticeMapper.selectByStudentAndPractice(studentId, practiceId);
        return studentPractice != null;
    }

    @Override
    @Transactional
    public boolean saveStudentPracticeForCurrentStudent(StudentPractice studentPractice) {
        Long stuId = authUtil.currentStudentId();
        Long targetPracticeId = resolvePracticeId(studentPractice, stuId);
        authUtil.requireCourseAccess(stuId, requirePractice(targetPracticeId).getCouId());
        studentPractice.setPraId(targetPracticeId);
        studentPractice.setStuId(stuId);
        if (!saveStudentPractice(studentPractice)) {
            throw new BusinessException("保存失败");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateStudentPracticeForCurrentStudent(StudentPractice studentPractice) {
        Long stuId = authUtil.currentStudentId();
        Long targetPracticeId = resolvePracticeId(studentPractice, stuId);
        authUtil.requireCourseAccess(stuId, requirePractice(targetPracticeId).getCouId());
        studentPractice.setPraId(targetPracticeId);
        studentPractice.setStuId(stuId);
        if (!updateStudentPractice(studentPractice)) {
            throw new BusinessException("更新失败");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteStudentPracticeForCurrentStudent(Long id) {
        Long stuId = authUtil.currentStudentId();
        StudentPractice existing = studentPracticeMapper.selectByPrimaryKey(id);
        if (existing == null) {
            throw new BusinessException(404, "报名记录不存在");
        }
        if (!stuId.equals(existing.getStuId())) {
            throw new BusinessException(403, "只能操作自己的报名");
        }
        if (!deleteStudentPractice(id)) {
            throw new BusinessException("删除失败");
        }
        return true;
    }

    private Long resolvePracticeId(StudentPractice studentPractice, Long stuId) {
        Long targetPracticeId = studentPractice.getPraId();
        if (studentPractice.getId() != null) {
            StudentPractice existing = studentPracticeMapper.selectByPrimaryKey(studentPractice.getId());
            if (existing == null) {
                throw new BusinessException(404, "报名记录不存在");
            }
            if (!stuId.equals(existing.getStuId())) {
                throw new BusinessException(403, "只能操作自己的报名");
            }
            if (targetPracticeId == null) {
                targetPracticeId = existing.getPraId();
            }
        }
        if (targetPracticeId == null) {
            throw new BusinessException(400, "实践ID不能为空");
        }
        return targetPracticeId;
    }

    private Practice requirePractice(Long practiceId) {
        Practice practice = practiceService.getPracticeById(practiceId);
        if (practice == null) {
            throw new BusinessException(404, "实践不存在");
        }
        return practice;
    }
}
