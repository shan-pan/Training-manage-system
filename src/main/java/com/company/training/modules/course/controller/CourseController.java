package com.company.training.modules.course.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.course.dto.CourseSearchDTO;
import com.company.training.modules.course.dto.CourseStatusDTO;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.modules.course.service.CourseService;
import com.company.training.modules.course.vo.CourseClickVO;
import com.company.training.modules.course.vo.CourseDetailVO;
import com.company.training.modules.course.vo.CourseQueryVO;
import com.company.training.modules.course.vo.CourseShareVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.student.entity.Student;
import com.github.pagehelper.PageInfo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供课程接口（列表、详情、搜索、上下架、点击/分享）
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/list")
    public Result<PageInfo<CourseVO>> getCourseList(CourseQueryVO queryVO) {
        return Result.success(courseService.getCourseList(queryVO));
    }

    @GetMapping("/{id}")
    public Result<CourseVO> getCourseById(@PathVariable Long id) {
        return Result.success(courseService.getCourseById(id));
    }

    @PostMapping
    public Result<Boolean> saveCourse(@RequestBody Course course) {
        return Result.success(courseService.createCourseForCurrentTeacher(course));
    }

    @PutMapping
    public Result<Boolean> updateCourse(@RequestBody Course course) {
        return Result.success(courseService.updateCourseForCurrentTeacher(course));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCourse(@PathVariable Long id) {
        return Result.success(courseService.deleteCourseForCurrentTeacher(id));
    }

    /** 课程上下架：0 草稿 / 1 上架 / 2 下架 */
    @PutMapping("/{id}/status")
    public Result<Boolean> updateCourseStatus(@PathVariable Long id,
                                              @Valid @RequestBody CourseStatusDTO dto) {
        return Result.success(courseService.updateStatusForCurrentTeacher(id, dto.getStatus()));
    }

    @GetMapping("/types")
    public Result<List<CourseType>> getCourseTypeTree() {
        return Result.success(courseService.getCourseTypeTree());
    }

    /**
     * 获取课程详情页信息。
     * <p>
     * 学生端传 stuId：返回学生积分、收藏/点赞状态，并计入一次点击量；
     * 教师端不传 stuId：跳过学生个人字段，且不计入点击量（避免管理端预览虚增数据）。
     */
    @GetMapping("/detail/{courseId}")
    public Result<CourseDetailVO> getCourseDetailInfo(@PathVariable Long courseId,
                                                      @RequestParam(required = false) Long stuId) {
        return Result.success(courseService.getCourseDetailForCurrentUser(courseId, stuId));
    }

    /** 搜索课程；keyword 同时写入 Redis 热门搜索 ZSet。 */
    @GetMapping("/search")
    public Result<PageInfo<CourseVO>> searchCourses(CourseSearchDTO dto) {
        return Result.success(courseService.searchCourses(dto));
    }

    /** 热门搜索 */
    @GetMapping("/hot-searches")
    public Result<List<String>> getHotSearches() {
        return Result.success(courseService.getHotSearches());
    }

    /** 显式记录点击 */
    @PostMapping("/{id}/click")
    public Result<CourseClickVO> recordClick(@PathVariable Long id) {
        return Result.success(courseService.recordClick(id));
    }

    /** 课程学生名单（购买 + 班级），教师端使用 */
    @GetMapping("/{id}/students")
    public Result<List<Student>> courseStudents(@PathVariable Long id) {
        return Result.success(courseService.getStudentsForCurrentTeacher(id));
    }

    /** 分享 +1，返回当前分享数 */
    @PostMapping("/{id}/share")
    public Result<CourseShareVO> share(@PathVariable Long id) {
        return Result.success(courseService.share(id));
    }
}
