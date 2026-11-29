package com.company.training.modules.interaction.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.interaction.entity.StudentCourseCollection;
import com.company.training.modules.interaction.mapper.StudentCourseCollectionMapper;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import com.company.training.modules.interaction.vo.CourseCollectionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class StudentCourseCollectionServiceImpl implements StudentCourseCollectionService {

    private final StudentCourseCollectionMapper collectionMapper;
    private final CourseMapper courseMapper;
    private final AuthUtil authUtil;

    public StudentCourseCollectionServiceImpl(StudentCourseCollectionMapper collectionMapper,
                                              CourseMapper courseMapper,
                                              AuthUtil authUtil) {
        this.collectionMapper = collectionMapper;
        this.courseMapper = courseMapper;
        this.authUtil = authUtil;
    }

    @Override
    @Transactional
    public String addCollection(Long couId) {
        Long stuId = authUtil.currentStudentId();
        if (collectionMapper.checkCollectionExists(stuId, couId) > 0) {
            log.debug("重复收藏: stuId={}, couId={}", stuId, couId);
            throw new BusinessException("已经收藏过该课程");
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
            throw new BusinessException("收藏失败");
        }
        courseMapper.incrementCollectionCount(couId, 1);
        log.info("收藏课程: stuId={}, couId={}", stuId, couId);
        return "收藏成功";
    }

    @Override
    @Transactional
    public String removeCollection(Long couId) {
        Long stuId = authUtil.currentStudentId();
        int result = collectionMapper.logicalDeleteByStuIdAndCouId(stuId, couId);
        if (result <= 0) {
            throw new BusinessException("取消收藏失败，未找到收藏记录");
        }
        courseMapper.incrementCollectionCount(couId, -1);
        log.info("取消收藏课程: stuId={}, couId={}", stuId, couId);
        return "取消收藏成功";
    }

    @Override
    public List<CourseCollectionVO> getCollections(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return collectionMapper.selectCollectionsByStuId(stuId);
    }

    @Override
    public boolean checkForCurrentStudent(Long couId) {
        return collectionMapper.checkCollectionExists(authUtil.currentStudentId(), couId) > 0;
    }

    @Override
    public boolean checkCollectionStatus(Long stuId, Long couId) {
        return collectionMapper.checkCollectionExists(stuId, couId) > 0;
    }

    @Override
    public int getCollectionCountByCouId(Long couId) {
        return collectionMapper.getCollectionCountByCouId(couId);
    }
}
