package com.company.training.modules.interaction.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.interaction.entity.StudentCourseFancy;
import com.company.training.common.web.Result;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.interaction.mapper.StudentCourseFancyMapper;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StudentCourseFancyServiceImpl implements StudentCourseFancyService {

    private final StudentCourseFancyMapper fancyMapper;
    private final CourseMapper courseMapper;

    public StudentCourseFancyServiceImpl(StudentCourseFancyMapper fancyMapper,
                                         CourseMapper courseMapper) {
        this.fancyMapper = fancyMapper;
        this.courseMapper = courseMapper;
    }

    @Override
    @Transactional
    public Result addFancy(Long stuId, Long couId) {
        if (fancyMapper.checkFancyExists(stuId, couId) > 0) {
            log.debug("重复点赞: stuId={}, couId={}", stuId, couId);
            return Result.error("已经点赞过该课程");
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
            return Result.error("点赞失败");
        }
        courseMapper.incrementFancyCount(couId, 1);
        log.info("点赞课程: stuId={}, couId={}", stuId, couId);
        return Result.success("点赞成功");
    }

    @Override
    @Transactional
    public Result removeFancy(Long stuId, Long couId) {
        int result = fancyMapper.logicalDeleteByStuIdAndCouId(stuId, couId);
        if (result <= 0) {
            return Result.error("取消点赞失败，未找到点赞记录");
        }
        courseMapper.incrementFancyCount(couId, -1);
        log.info("取消点赞课程: stuId={}, couId={}", stuId, couId);
        return Result.success("取消点赞成功");
    }

    @Override
    public Result getFanciesByStuId(Long stuId) {
        List<Map<String, Object>> fancies = fancyMapper.selectFanciesByStuId(stuId);
        return Result.success(fancies);
    }

    @Override
    public Result checkFancyStatus(Long stuId, Long couId) {
        return Result.success(fancyMapper.checkFancyExists(stuId, couId) > 0);
    }

    @Override
    public Result getFancyCountByCouId(Long couId) {
        return Result.success(fancyMapper.getFancyCountByCouId(couId));
    }
}
