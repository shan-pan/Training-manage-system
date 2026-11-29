package com.company.training.modules.practice.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.practice.vo.PracticeVO;
import com.company.training.modules.practice.mapper.PracticeMapper;
import com.company.training.modules.practice.service.PracticeService;
import com.company.training.modules.course.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class PracticeServiceImpl implements PracticeService {

    @Autowired
    private PracticeMapper practiceMapper;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public List<Practice> getPracticeList(Long courseId) {
        return practiceMapper.selectByCourseId(courseId);
    }

    @Override
    public List<PracticeVO> getAllPractices() {
        return practiceMapper.selectAllVO();
    }

    @Override
    public List<PracticeVO> getPracticesByTeacherId(Long teacherId) {
        authUtil.requireSelfTeacher(teacherId);
        return practiceMapper.selectVOByTeacherId(teacherId);
    }

    @Override
    public Course getCourseInfo(Long courseId) {
        return courseService.getCourseById(courseId);
    }

    @Override
    @Transactional
    public boolean savePractice(Practice practice) {
        authUtil.requireTeacher();
        Long teacherId = authUtil.currentTeacherId();
        if (practice.getCouId() != null) {
            requireOwnCourse(practice.getCouId());
        }
        if (practice.getTeaId() == null) {
            practice.setTeaId(teacherId);
        } else if (!teacherId.equals(practice.getTeaId())) {
            throw new BusinessException(403, "只能创建自己的实践");
        }
        if (practice.getId() == null) {
            // 新增实践时，从课程中获取tea_id
            if (practice.getCouId() != null && practice.getTeaId() == null) {
                Course course = courseService.getCourseById(practice.getCouId());
                if (course != null && course.getTeaId() != null) {
                    practice.setTeaId(course.getTeaId());
                }
            }
            boolean success = practiceMapper.insert(practice) > 0;
            log.info("新增实践: id={}, courseId={}, name={}",
                    practice.getId(), practice.getCouId(), practice.getPraName());
            return success;
        } else {
            // 更新实践
            boolean success = practiceMapper.updateByPrimaryKey(practice) > 0;
            log.info("更新实践: id={}, courseId={}, name={}",
                    practice.getId(), practice.getCouId(), practice.getPraName());
            return success;
        }
    }

    @Override
    @Transactional
    public boolean updatePractice(Practice practice) {
        authUtil.requireTeacher();
        Practice existing = practiceMapper.selectByPrimaryKey(practice.getId());
        if (existing == null) {
            throw new BusinessException(404, "实践不存在");
        }
        requireOwnPractice(existing);
        if (practice.getCouId() != null && !practice.getCouId().equals(existing.getCouId())) {
            requireOwnCourse(practice.getCouId());
        }
        boolean success = practiceMapper.updateByPrimaryKey(practice) > 0;
        log.info("更新实践: id={}, courseId={}, name={}",
                practice.getId(), practice.getCouId(), practice.getPraName());
        return success;
    }

    @Override
    @Transactional
    public boolean deletePractice(Long id) {
        authUtil.requireTeacher();
        Practice existing = practiceMapper.selectByPrimaryKey(id);
        if (existing == null) {
            throw new BusinessException(404, "实践不存在");
        }
        requireOwnPractice(existing);
        boolean success = practiceMapper.deleteByPrimaryKey(id) > 0;
        log.info("删除实践: id={}, success={}", id, success);
        return success;
    }

    @Override
    @Transactional
    public boolean batchSavePractices(List<Practice> practices) {
        authUtil.requireTeacher();
        if (practices == null || practices.isEmpty()) {
            throw new BusinessException(400, "实践列表不能为空");
        }
        Long courseId = practices.get(0).getCouId();
        if (courseId == null) {
            throw new BusinessException(400, "实践缺少课程ID");
        }
        Long teacherId = authUtil.currentTeacherId();
        for (Practice practice : practices) {
            if (!courseId.equals(practice.getCouId())) {
                throw new BusinessException(400, "同一批次的实践必须属于同一课程");
            }
            if (practice.getTeaId() != null && !teacherId.equals(practice.getTeaId())) {
                throw new BusinessException(403, "只能创建自己的实践");
            }
        }
        requireOwnCourse(courseId);

        // 先删除原有实践
        practiceMapper.deleteByCourseId(courseId);

        // 获取课程信息以获取tea_id
        Course course = courseService.getCourseById(courseId);
        Long teaId = course != null ? course.getTeaId() : null;

        // 批量插入新实践
        practices.forEach(practice -> {
            practice.setId(null); // 确保新增
            if (practice.getTeaId() == null && teaId != null) {
                practice.setTeaId(teaId); // 设置tea_id
            }
            practiceMapper.insert(practice);
        });

        log.info("批量保存实践: courseId={}, count={}", courseId, practices.size());
        return true;
    }

    @Override
    public Practice getPracticeById(Long id) {
        return practiceMapper.selectByPrimaryKey(id);
    }

    private void requireOwnPractice(Practice practice) {
        Long teacherId = authUtil.currentTeacherId();
        if (practice.getTeaId() == null || !teacherId.equals(practice.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的实践");
        }
    }

    private void requireOwnCourse(Long couId) {
        Course course = courseService.getCourseById(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId();
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的实践");
        }
    }
}
