package com.company.training.modules.interaction.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.interaction.entity.StudentCourseCollection;
import com.company.training.common.web.Result;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.interaction.mapper.StudentCourseCollectionMapper;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StudentCourseCollectionServiceImpl implements StudentCourseCollectionService {

    private final StudentCourseCollectionMapper collectionMapper;
    private final CourseMapper courseMapper;

    public StudentCourseCollectionServiceImpl(StudentCourseCollectionMapper collectionMapper,
                                              CourseMapper courseMapper) {
        this.collectionMapper = collectionMapper;
        this.courseMapper = courseMapper;
    }

    @Override
    @Transactional
    public Result addCollection(Long stuId, Long couId) {
        if (collectionMapper.checkCollectionExists(stuId, couId) > 0) {
            log.debug("重复收藏: stuId={}, couId={}", stuId, couId);
            return Result.error("已经收藏过该课程");
        }

        int result;
        StudentCourseCollection deleted = collectionMapper.selectByStuIdAndCouIdIncludeDeleted(stuId, couId);
        if (deleted != null && deleted.getDeleted() != null && deleted.getDeleted() == 1) {
            deleted.setDeleted(0);
            deleted.setUpdateTime(LocalDateTime.now());
            result = collectionMapper.updateByPrimaryKey(deleted);
        } else {
            result = collectionMapper.insert(new StudentCourseCollection(stuId, couId));
        }

        if (result <= 0) {
            return Result.error("收藏失败");
        }
        courseMapper.incrementCollectionCount(couId, 1);
        log.info("收藏课程: stuId={}, couId={}", stuId, couId);
        return Result.success("收藏成功");
    }

    @Override
    @Transactional
    public Result removeCollection(Long stuId, Long couId) {
        int result = collectionMapper.logicalDeleteByStuIdAndCouId(stuId, couId);
        if (result <= 0) {
            return Result.error("取消收藏失败，未找到收藏记录");
        }
        courseMapper.incrementCollectionCount(couId, -1);
        log.info("取消收藏课程: stuId={}, couId={}", stuId, couId);
        return Result.success("取消收藏成功");
    }

    @Override
    public Result getCollectionsByStuId(Long stuId) {
        List<Map<String, Object>> collections = collectionMapper.selectCollectionsByStuId(stuId);
        return Result.success(collections);
    }

    @Override
    public Result checkCollectionStatus(Long stuId, Long couId) {
        return Result.success(collectionMapper.checkCollectionExists(stuId, couId) > 0);
    }

    @Override
    public Result getCollectionCountByCouId(Long couId) {
        return Result.success(collectionMapper.getCollectionCountByCouId(couId));
    }
}
