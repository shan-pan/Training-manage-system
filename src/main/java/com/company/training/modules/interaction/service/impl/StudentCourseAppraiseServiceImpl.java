package com.company.training.modules.interaction.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseStatisticsVO;
import com.company.training.modules.interaction.vo.AppraiseVO;
import com.company.training.modules.interaction.mapper.StudentCourseAppraiseMapper;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class StudentCourseAppraiseServiceImpl implements StudentCourseAppraiseService {

    @Autowired
    private StudentCourseAppraiseMapper studentCourseAppraiseMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public boolean saveAppraise(StudentCourseAppraise appraise) {
        try {
            appraise.setCreateTime(LocalDateTime.now());
            appraise.setUpdateTime(LocalDateTime.now());
            appraise.setDeleted(0);
            boolean success = studentCourseAppraiseMapper.insert(appraise) > 0;
            log.info("提交课程评价: stuId={}, couId={}, score={}",
                    appraise.getStuId(), appraise.getCouId(), appraise.getEvaluateScore());
            return success;
        } catch (Exception e) {
            log.error("提交课程评价失败: stuId={}, couId={}",
                    appraise.getStuId(), appraise.getCouId(), e);
            return false;
        }
    }

    @Override
    public boolean updateAppraise(StudentCourseAppraise appraise) {
        try {
            appraise.setUpdateTime(LocalDateTime.now());
            boolean success = studentCourseAppraiseMapper.updateByPrimaryKey(appraise) > 0;
            log.info("更新课程评价: stuId={}, couId={}", appraise.getStuId(), appraise.getCouId());
            return success;
        } catch (Exception e) {
            log.error("更新课程评价失败: id={}", appraise.getId(), e);
            return false;
        }
    }

    @Override
    public boolean deleteAppraise(Long id) {
        try {
            boolean success = studentCourseAppraiseMapper.logicalDeleteByPrimaryKey(id) > 0;
            log.info("删除课程评价: id={}, success={}", id, success);
            return success;
        } catch (Exception e) {
            log.error("删除课程评价失败: id={}", id, e);
            return false;
        }
    }

    @Override
    public StudentCourseAppraise getAppraiseById(Long id) {
        return studentCourseAppraiseMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<StudentCourseAppraise> getAppraisesByCourseId(Long couId) {
        return studentCourseAppraiseMapper.selectByCourseId(couId);
    }

    @Override
    public StudentCourseAppraise getAppraiseByStudentAndCourse(Long stuId, Long couId) {
        return studentCourseAppraiseMapper.selectByStudentAndCourse(stuId, couId);
    }

    @Override
    public List<StudentCourseAppraise> getAppraisesByStudentId(Long stuId) {
        return studentCourseAppraiseMapper.selectByStudentId(stuId);
    }

    @Override
    public List<AppraiseVO> getAppraiseVOsByCourseId(Long couId) {
        return studentCourseAppraiseMapper.selectVOByCourseId(couId);
    }

    @Override
    public List<AppraiseVO> getAppraiseVOsByStudentId(Long stuId) {
        return studentCourseAppraiseMapper.selectVOByStudentId(stuId);
    }

    @Override
    public AppraiseStatisticsVO getCourseAppraiseStatistics(Long couId) {
        AppraiseStatisticsVO statistics = new AppraiseStatisticsVO();

        Double averageScore = studentCourseAppraiseMapper.selectAverageScoreByCourseId(couId);
        statistics.setAverageScore(averageScore != null ? Math.round(averageScore * 10.0) / 10.0 : 0.0);

        Integer totalCount = studentCourseAppraiseMapper.selectTotalCountByCourseId(couId);
        statistics.setTotalCount(totalCount != null ? totalCount : 0);

        statistics.setAppraises(studentCourseAppraiseMapper.selectVOByCourseId(couId));
        return statistics;
    }

    @Override
    public String submitAppraiseForCurrentStudent(StudentCourseAppraise appraise) {
        Long stuId = authUtil.currentStudentId();
        authUtil.requireCourseAccess(stuId, appraise.getCouId());
        appraise.setStuId(stuId);

        StudentCourseAppraise existing =
                studentCourseAppraiseMapper.selectByStudentAndCourse(stuId, appraise.getCouId());
        boolean success;
        if (existing != null) {
            appraise.setId(existing.getId());
            success = updateAppraise(appraise);
        } else {
            success = saveAppraise(appraise);
        }
        if (!success) {
            throw new BusinessException("评价提交失败");
        }
        return "评价提交成功";
    }

    @Override
    public StudentCourseAppraise getAppraiseForCurrentStudent(Long couId) {
        return studentCourseAppraiseMapper.selectByStudentAndCourse(authUtil.currentStudentId(), couId);
    }

    @Override
    public List<AppraiseVO> getMyAppraisesForCurrentStudent() {
        return studentCourseAppraiseMapper.selectVOByStudentId(authUtil.currentStudentId());
    }

    @Override
    public String deleteAppraiseForCurrentStudent(Long id) {
        Long stuId = authUtil.currentStudentId();
        StudentCourseAppraise appraise = studentCourseAppraiseMapper.selectByPrimaryKey(id);
        if (appraise == null) {
            throw new BusinessException(404, "评价不存在");
        }
        if (!appraise.getStuId().equals(stuId)) {
            throw new BusinessException(403, "无权删除此评价");
        }
        if (!deleteAppraise(id)) {
            throw new BusinessException("评价删除失败");
        }
        return "评价删除成功";
    }

    @Override
    public List<AppraiseVO> getAppraisesForTeacher(Long couId) {
        authUtil.requireTeacher();
        requireOwnCourse(couId);
        return studentCourseAppraiseMapper.selectVOByCourseId(couId);
    }

    @Override
    public boolean deleteAppraiseForTeacher(Long id) {
        authUtil.requireTeacher();
        StudentCourseAppraise appraise = studentCourseAppraiseMapper.selectByPrimaryKey(id);
        if (appraise == null) {
            throw new BusinessException(404, "评价不存在");
        }
        requireOwnCourse(appraise.getCouId());
        return deleteAppraise(id);
    }

    private void requireOwnCourse(Long couId) {
        Long teacherId = authUtil.currentTeacherId();
        Course course = courseMapper.selectByPrimaryKey(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的评价");
        }
    }
}
