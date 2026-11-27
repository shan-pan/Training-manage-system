package com.company.training.modules.course.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.course.mapper.CourseTypeMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.course.service.CourseService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.training.modules.teacher.entity.Teacher;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private CourseTypeMapper courseTypeMapper;

    @Override
    public PageInfo<CourseVO> getCourseList(CourseQueryVO queryVO) {
        PageHelper.startPage(queryVO.getPageNum(), queryVO.getPageSize());
        List<Course> courses = courseMapper.selectByCondition(queryVO);
        PageInfo<Course> sourcePage = new PageInfo<>(courses);

        List<CourseVO> courseVOs = courses.stream().map(course -> {
            CourseVO vo = new CourseVO();
            BeanUtils.copyProperties(course, vo);

            // 设置教师名称
            if (course.getTeaId() != null) {
                vo.setTeaName(teacherMapper.selectByPrimaryKey(course.getTeaId()).getTeaName());
            }

            // 设置类型名称
            if (course.getCouTypeId() != null) {
                vo.setTypeName(courseTypeMapper.selectByPrimaryKey(course.getCouTypeId()).getTypeName());
            }

            if (course.getCouParTypeId() != null) {
                vo.setParentTypeName(courseTypeMapper.selectByPrimaryKey(course.getCouParTypeId()).getTypeName());
            }

            return vo;
        }).collect(Collectors.toList());

        // 转换 VO 会生成新 List，必须保留 PageHelper 的分页元数据
        PageInfo<CourseVO> result = new PageInfo<>(courseVOs);
        result.setTotal(sourcePage.getTotal());
        result.setPageNum(sourcePage.getPageNum());
        result.setPageSize(sourcePage.getPageSize());
        result.setPages(sourcePage.getPages());
        result.setHasNextPage(sourcePage.isHasNextPage());
        result.setHasPreviousPage(sourcePage.isHasPreviousPage());
        return result;
    }

    @Override
    public Course getCourseById(Long id) {
        Course course = courseMapper.selectByPrimaryKey(id);
        if (course == null) {
            return null;
        }
        
        // 转换为CourseVO并设置教师名称
        CourseVO vo = new CourseVO();
        BeanUtils.copyProperties(course, vo);
        
        // 设置教师名称
        if (course.getTeaId() != null) {
            Teacher teacher = teacherMapper.selectByPrimaryKey(course.getTeaId());
            if (teacher != null) {
                vo.setTeaName(teacher.getTeaName());
            }
        }
        
        // 设置类型名称
        if (course.getCouTypeId() != null) {
            CourseType courseType = courseTypeMapper.selectByPrimaryKey(course.getCouTypeId());
            if (courseType != null) {
                vo.setTypeName(courseType.getTypeName());
            }
        }
        
        if (course.getCouParTypeId() != null) {
            CourseType parentType = courseTypeMapper.selectByPrimaryKey(course.getCouParTypeId());
            if (parentType != null) {
                vo.setParentTypeName(parentType.getTypeName());
            }
        }
        
        return vo;
    }

    @Override
    @Transactional
    public boolean saveCourse(Course course) {
        if (course.getId() == null) {
            boolean success = courseMapper.insert(course) > 0;
            log.info("创建课程: id={}, name={}, teacherId={}, status={}",
                    course.getId(), course.getCouName(), course.getTeaId(), course.getStatus());
            return success;
        } else {
            boolean success = courseMapper.updateByPrimaryKey(course) > 0;
            log.info("更新课程: id={}, name={}, teacherId={}, status={}",
                    course.getId(), course.getCouName(), course.getTeaId(), course.getStatus());
            return success;
        }
    }

    @Override
    @Transactional
    public boolean updateCourse(Course course) {
        boolean success = courseMapper.updateByPrimaryKey(course) > 0;
        log.info("更新课程: id={}, name={}, status={}", course.getId(), course.getCouName(), course.getStatus());
        return success;
    }

    @Override
    @Transactional
    public boolean deleteCourse(Long id) {
        boolean success = courseMapper.deleteByPrimaryKey(id) > 0;
        log.info("删除课程: id={}, success={}", id, success);
        return success;
    }

    @Override
    public List<CourseType> getCourseTypeTree() {
        List<CourseType> parentTypes = courseTypeMapper.selectByParentId(0L);
        parentTypes.forEach(parent -> {
            List<CourseType> children = courseTypeMapper.selectByParentId(parent.getId());
            parent.setChildren(children);
            parent.setCourseCount(courseTypeMapper.countCourses(parent.getId()));
            children.forEach(child -> child.setCourseCount(courseTypeMapper.countCourses(child.getId())));
        });
        return parentTypes;
    }

    @Override
    @Transactional
    public boolean updateChapterNum(Long courseId, int num) {
        boolean success = courseMapper.updateChapterNum(courseId, num) > 0;
        log.debug("更新课程章节数: courseId={}, delta={}, success={}", courseId, num, success);
        return success;
    }

}
