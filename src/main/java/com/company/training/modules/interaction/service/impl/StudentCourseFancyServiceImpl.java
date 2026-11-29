package com.company.training.modules.interaction.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.interaction.entity.StudentCourseFancy;
import com.company.training.modules.interaction.mapper.StudentCourseFancyMapper;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import com.company.training.modules.interaction.vo.CourseFancyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class StudentCourseFancyServiceImpl implements StudentCourseFancyService {

    private final StudentCourseFancyMapper fancyMapper;
    private final CourseMapper courseMapper;
    private final AuthUtil authUtil;

    public StudentCourseFancyServiceImpl(StudentCourseFancyMapper fancyMapper,
                                         CourseMapper courseMapper,
                                         AuthUtil authUtil) {
        this.fancyMapper = fancyMapper;
        this.courseMapper = courseMapper;
        this.authUtil = authUtil;
    }

    @Override
    @Transactional
    public String addFancy(Long couId) {
        Long stuId = authUtil.currentStudentId();
        if (fancyMapper.checkFancyExists(stuId, couId) > 0) {
            throw new BusinessException("已经点赞过该课程");
        }

        int result;
        StudentCourseFancy deleted = fancyMapper.selectByStuIdAndCouIdIncludeDeleted(stuId, couId);
        if (deleted != null && deleted.getDeleted() != null && deleted.getDeleted() == 1) {
            deleted.setDeleted(0);
            deleted.setUpdateTime(LocalDateTime.now());
            result = fancyMapper.updateByPrimaryKey(deleted);
        } else {
            result = fancyMapper.insert(new StudentCourseFancy(stuId, couId));
        }

        if (result <= 0) {
            throw new BusinessException("点赞失败");
        }
        courseMapper.incrementFancyCount(couId, 1);
        log.info("点赞课程: stuId={}, couId={}", stuId, couId);
        return "点赞成功";
    }

    @Override
    @Transactional
    public String removeFancy(Long couId) {
        Long stuId = authUtil.currentStudentId();
        int result = fancyMapper.logicalDeleteByStuIdAndCouId(stuId, couId);
        if (result <= 0) {
            throw new BusinessException("取消点赞失败，未找到点赞记录");
        }
        courseMapper.incrementFancyCount(couId, -1);
        log.info("取消点赞课程: stuId={}, couId={}", stuId, couId);
        return "取消点赞成功";
    }

    @Override
    public List<CourseFancyVO> getFancies(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return fancyMapper.selectFanciesByStuId(stuId);
    }

    @Override
    public boolean checkForCurrentStudent(Long couId) {
        return fancyMapper.checkFancyExists(authUtil.currentStudentId(), couId) > 0;
    }

    @Override
    public boolean checkFancyStatus(Long stuId, Long couId) {
        return fancyMapper.checkFancyExists(stuId, couId) > 0;
    }

    @Override
    public int getFancyCountByCouId(Long couId) {
        return fancyMapper.getFancyCountByCouId(couId);
    }
}
