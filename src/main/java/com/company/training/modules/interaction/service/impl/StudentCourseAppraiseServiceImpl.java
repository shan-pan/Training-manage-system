package com.company.training.modules.interaction.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.interaction.entity.StudentCourseAppraise;
import com.company.training.modules.interaction.vo.AppraiseVO;
import com.company.training.modules.interaction.mapper.StudentCourseAppraiseMapper;
import com.company.training.modules.interaction.service.StudentCourseAppraiseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StudentCourseAppraiseServiceImpl implements StudentCourseAppraiseService {

    @Autowired
    private StudentCourseAppraiseMapper studentCourseAppraiseMapper;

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
    public Map<String, Object> getCourseAppraiseStatistics(Long couId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取平均评分
        Double averageScore = studentCourseAppraiseMapper.selectAverageScoreByCourseId(couId);
        statistics.put("averageScore", averageScore != null ? Math.round(averageScore * 10.0) / 10.0 : 0.0);
        
        // 获取评价总数
        Integer totalCount = studentCourseAppraiseMapper.selectTotalCountByCourseId(couId);
        statistics.put("totalCount", totalCount != null ? totalCount : 0);
        
        // 获取评价列表（带学生名/课程名）
        List<AppraiseVO> appraises = studentCourseAppraiseMapper.selectVOByCourseId(couId);
        statistics.put("appraises", appraises);
        
        return statistics;
    }
}
