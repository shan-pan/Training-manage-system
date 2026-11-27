package com.company.training.modules.course.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.course.service.CourseService;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.interaction.service.StudentCourseCollectionService;
import com.company.training.modules.interaction.service.StudentCourseFancyService;
import com.company.training.modules.student.service.StudentService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 提供课程接口（列表、详情、搜索、上下架、点击/分享）
 */
@Slf4j
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private StudentCourseCollectionService collectionService;
    
    @Autowired
    private StudentCourseFancyService fancyService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private StudentOrderMapper studentOrderMapper;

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

    @GetMapping("/list")
    public Result<PageInfo<CourseVO>> getCourseList(CourseQueryVO queryVO) {
        PageInfo<CourseVO> pageInfo = courseService.getCourseList(queryVO);
        return Result.success(pageInfo);
    }

    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return Result.success(course);
    }

    @PostMapping
    public Result<Boolean> saveCourse(@RequestBody Course course, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Long teacherId = authUtil.currentTeacherId(request);
        if (course.getTeaId() == null) {
            course.setTeaId(teacherId);
        } else if (!teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能创建自己的课程");
        }
        boolean success = courseService.saveCourse(course);
        return success ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> updateCourse(@RequestBody Course course, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        requireOwnCourse(request, course.getId());
        boolean success = courseService.updateCourse(course);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCourse(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        requireOwnCourse(request, id);
        boolean success = courseService.deleteCourse(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    /**
     * 课程上下架：0 草稿 / 1 上架 / 2 下架
     */
    @PutMapping("/{id}/status")
    public Result<Boolean> updateCourseStatus(@PathVariable Long id,
                                              @RequestBody Map<String, Object> body,
                                              HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Object raw = body.get("status");
        if (raw == null) {
            throw new BusinessException("缺少 status 参数");
        }
        int status;
        try {
            status = Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            log.warn("参数格式错误: {}", e.getMessage());
            throw new BusinessException("status 必须为 0/1/2");
        }
        if (status < 0 || status > 2) {
            throw new BusinessException("status 只能为 0(草稿)、1(上架)、2(下架)");
        }
        Course course = courseService.getCourseById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        requireOwnCourse(request, course);
        course.setStatus(status);
        boolean success = courseService.updateCourse(course);
        return success ? Result.success(true) : Result.error("更新课程状态失败");
    }

    @GetMapping("/types")
    public Result<List<CourseType>> getCourseTypeTree() {
        List<CourseType> typeTree = courseService.getCourseTypeTree();
        return Result.success(typeTree);
    }
    
    /**
     * 获取课程详情页信息（包含学生积分、收藏状态、点赞状态等）
     */
    @GetMapping("/detail/{courseId}")
    public Result<Map<String, Object>> getCourseDetailInfo(@PathVariable Long courseId,
                                                           @RequestParam Long stuId,
                                                           HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        Course course = courseService.getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Student student = studentService.getStudentById(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }

        boolean isCollected = Boolean.TRUE.equals(
                collectionService.checkCollectionStatus(stuId, courseId).getData());
        boolean isFancied = Boolean.TRUE.equals(
                fancyService.checkFancyStatus(stuId, courseId).getData());
        int fancyCount = toInt(fancyService.getFancyCountByCouId(courseId).getData());
        int collectionCount = toInt(collectionService.getCollectionCountByCouId(courseId).getData());

        // 详情页浏览计入点击量
        courseMapper.incrementClicks(courseId);
        course.setClicks((course.getClicks() == null ? 0L : course.getClicks()) + 1);

        Map<String, Object> detailInfo = new LinkedHashMap<>();
        detailInfo.put("course", course);
        detailInfo.put("studentPoints", student.getStuScore());
        detailInfo.put("requiredPoints", course.getCouPrice());
        detailInfo.put("isCollected", isCollected);
        detailInfo.put("isFancied", isFancied);
        detailInfo.put("fancyCount", fancyCount);
        detailInfo.put("collectionCount", collectionCount);
        return Result.success(detailInfo);
    }

    /**
     * 搜索课程；keyword 同时写入 Redis 热门搜索 ZSet。
     * category / sortBy 由 SQL 真正生效，前端可改回服务端分页。
     */
    @GetMapping("/search")
    public Result<PageInfo<CourseVO>> searchCourses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "default") String sortBy,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        CourseQueryVO queryVO = new CourseQueryVO();
        queryVO.setKeyword(keyword);
        if (category != null && !category.isBlank()) {
            try {
                queryVO.setCategory(Long.parseLong(category.trim()));
            } catch (NumberFormatException e) {
                log.warn("参数格式错误: {}", e.getMessage());
                throw new BusinessException(400, "category 必须为数字分类ID");
            }
        }
        queryVO.setSortBy(sortBy);
        // 学生端搜索默认只返回上架课程
        queryVO.setStatus(status != null ? status : 1);
        queryVO.setPage(page);
        queryVO.setPageSize(pageSize);

        recordHotSearch(keyword);
        return Result.success(courseService.getCourseList(queryVO));
    }

    /** 热门搜索：Redis ZSet，为空时用默认词种子 */
    @GetMapping("/hot-searches")
    public Result<List<String>> getHotSearches() {
        try {
            if (Boolean.FALSE.equals(redis.hasKey(hotKey))) {
                for (String word : DEFAULT_HOT_SEARCHES) {
                    redis.opsForZSet().add(hotKey, word, 0);
                }
            }
            Set<String> words = redis.opsForZSet().reverseRange(hotKey, 0, hotSize - 1L);
            if (words == null || words.isEmpty()) {
                return Result.success(new ArrayList<>(DEFAULT_HOT_SEARCHES));
            }
            return Result.success(new ArrayList<>(words));
        } catch (org.springframework.dao.DataAccessException e) {
            log.warn("数据访问异常: {}", e.getMessage());
            // Redis 不可用时退回默认词，不影响搜索页
            return Result.success(new ArrayList<>(DEFAULT_HOT_SEARCHES));
        }
    }

    /** 显式记录点击 */
    @PostMapping("/{id}/click")
    public Result<Map<String, Object>> recordClick(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        courseMapper.incrementClicks(id);
        long clicks = (course.getClicks() == null ? 0L : course.getClicks()) + 1;
        return Result.success(Map.of("clicks", clicks));
    }

    /** 课程学生名单（购买 + 班级），教师端使用 */
    @GetMapping("/{id}/students")
    public Result<List<Student>> courseStudents(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Course course = courseService.getCourseById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        requireOwnCourse(request, course);
        return Result.success(studentOrderMapper.selectStudentsByCourseId(id));
    }

    /** 分享 +1，返回当前分享数 */
    @PostMapping("/{id}/share")
    public Result<Map<String, Object>> share(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        courseMapper.incrementShareCount(id);
        long shares = (course.getCouShareNum() == null ? 0L : course.getCouShareNum()) + 1;
        return Result.success(Map.of("shareCount", shares));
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
            // 热词统计失败不影响搜索主流程
        }
    }

    private int toInt(Object value) {
        return value instanceof Number number ? number.intValue() : 0;
    }

    private void requireOwnCourse(HttpServletRequest request, Long courseId) {
        requireOwnCourse(request, courseService.getCourseById(courseId));
    }

    private void requireOwnCourse(HttpServletRequest request, Course course) {
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId(request);
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的课程");
        }
    }
}
