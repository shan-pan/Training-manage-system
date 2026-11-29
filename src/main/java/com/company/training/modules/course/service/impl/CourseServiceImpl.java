package com.company.training.modules.course.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.dto.CourseSearchDTO;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.vo.CourseClickVO;
import com.company.training.modules.course.vo.CourseDetailVO;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseShareVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.course.mapper.CourseTypeMapper;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.course.service.CourseService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.training.modules.teacher.entity.Teacher;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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

    @Autowired
    private StudentCourseCollectionService collectionService;

    @Autowired
    private StudentCourseFancyService fancyService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentOrderMapper studentOrderMapper;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private StringRedisTemplate redis;

    @Value("${app.search.hot-key:training:search:hot}")
    private String hotKey;

    @Value("${app.search.hot-size:10}")
    private int hotSize;

    private static final List<String> DEFAULT_HOT_SEARCHES = List.of(
            "Python编程", "机器学习", "SpringBoot", "数据结构",
            "算法设计", "Web开发", "人工智能", "数据库设计"
    );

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
    public CourseVO getCourseById(Long id) {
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

    @Override
    public PageInfo<CourseVO> searchCourses(CourseSearchDTO dto) {
        CourseQueryVO queryVO = new CourseQueryVO();
        queryVO.setKeyword(dto.getKeyword());
        if (dto.getCategory() != null && !dto.getCategory().isBlank()) {
            try {
                queryVO.setCategory(Long.parseLong(dto.getCategory().trim()));
            } catch (NumberFormatException e) {
                log.warn("参数格式错误: {}", e.getMessage());
                throw new BusinessException(400, "category 必须为数字分类ID");
            }
        }
        queryVO.setSortBy(dto.getSortBy() != null ? dto.getSortBy() : "default");
        // 学生端搜索默认只返回上架课程
        queryVO.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        queryVO.setPage(dto.getPage() != null ? dto.getPage() : 1);
        queryVO.setPageSize(dto.getPageSize() != null ? dto.getPageSize() : 10);

        recordHotSearch(dto.getKeyword());
        return getCourseList(queryVO);
    }

    @Override
    public List<String> getHotSearches() {
        try {
            if (Boolean.FALSE.equals(redis.hasKey(hotKey))) {
                for (String word : DEFAULT_HOT_SEARCHES) {
                    redis.opsForZSet().add(hotKey, word, 0);
                }
            }
            Set<String> words = redis.opsForZSet().reverseRange(hotKey, 0, hotSize - 1L);
            if (words == null || words.isEmpty()) {
                return new ArrayList<>(DEFAULT_HOT_SEARCHES);
            }
            return new ArrayList<>(words);
        } catch (org.springframework.dao.DataAccessException e) {
            log.warn("数据访问异常: {}", e.getMessage());
            return new ArrayList<>(DEFAULT_HOT_SEARCHES);
        }
    }

    @Override
    public CourseDetailVO getCourseDetailForCurrentUser(Long courseId, Long stuId) {
        if (stuId == null) {
            authUtil.requireTeacher();
        } else {
            authUtil.requireSelfOrTeacher(stuId);
        }

        CourseVO course = getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }

        CourseDetailVO detailInfo = new CourseDetailVO();
        detailInfo.setCourse(course);
        detailInfo.setRequiredPoints(course.getCouPrice());
        detailInfo.setFancyCount(fancyService.getFancyCountByCouId(courseId));
        detailInfo.setCollectionCount(collectionService.getCollectionCountByCouId(courseId));

        if (stuId != null) {
            Student student = studentService.getStudentById(stuId);
            if (student == null) {
                throw new BusinessException(404, "学生不存在");
            }

            // 学生端浏览计入点击量
            courseMapper.incrementClicks(courseId);
            course.setClicks((course.getClicks() == null ? 0L : course.getClicks()) + 1);

            detailInfo.setStudentPoints(student.getStuScore());
            detailInfo.setIsCollected(collectionService.checkCollectionStatus(stuId, courseId));
            detailInfo.setIsFancied(fancyService.checkFancyStatus(stuId, courseId));
        }

        return detailInfo;
    }

    @Override
    public CourseClickVO recordClick(Long courseId) {
        CourseVO course = getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        courseMapper.incrementClicks(courseId);
        CourseClickVO result = new CourseClickVO();
        result.setClicks((course.getClicks() == null ? 0L : course.getClicks()) + 1);
        return result;
    }

    @Override
    public CourseShareVO share(Long courseId) {
        CourseVO course = getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        courseMapper.incrementShareCount(courseId);
        CourseShareVO result = new CourseShareVO();
        result.setShareCount((course.getCouShareNum() == null ? 0L : course.getCouShareNum()) + 1);
        return result;
    }

    @Override
    public List<Student> getStudentsForCurrentTeacher(Long courseId) {
        authUtil.requireTeacher();
        requireOwnCourse(courseId);
        return studentOrderMapper.selectStudentsByCourseId(courseId);
    }

    @Override
    @Transactional
    public boolean createCourseForCurrentTeacher(Course course) {
        authUtil.requireTeacher();
        Long teacherId = authUtil.currentTeacherId();
        if (course.getTeaId() == null) {
            course.setTeaId(teacherId);
        } else if (!teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能创建自己的课程");
        }
        if (!saveCourse(course)) {
            throw new BusinessException("保存失败");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateCourseForCurrentTeacher(Course course) {
        authUtil.requireTeacher();
        requireOwnCourse(course.getId());
        if (!updateCourse(course)) {
            throw new BusinessException("更新失败");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteCourseForCurrentTeacher(Long id) {
        authUtil.requireTeacher();
        requireOwnCourse(id);
        if (!deleteCourse(id)) {
            throw new BusinessException("删除失败");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateStatusForCurrentTeacher(Long id, Integer status) {
        authUtil.requireTeacher();
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("status 只能为 0(草稿)、1(上架)、2(下架)");
        }
        requireOwnCourse(id);
        CourseVO course = getCourseById(id);
        course.setStatus(status);
        if (!updateCourse(course)) {
            throw new BusinessException("更新课程状态失败");
        }
        return true;
    }

    private void requireOwnCourse(Long courseId) {
        CourseVO course = getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId();
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的课程");
        }
    }

    private void recordHotSearch(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }
        try {
            String term = keyword.trim();
            redis.opsForZSet().incrementScore(hotKey, term, 1);
            // 只保留前 100 个热词，避免 ZSet 无限增长
            redis.opsForZSet().removeRange(hotKey, 0, -101);
        } catch (org.springframework.dao.DataAccessException e) {
            log.warn("数据访问异常: {}", e.getMessage());
        }
    }
}
