package com.company.training.modules.clazz.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassQueryVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.common.web.Result;
import com.company.training.modules.clazz.service.impl.TeacherClassServiceImpl;
import com.company.training.modules.clazz.service.TrainingClassService;
import com.company.training.common.security.AuthUtil;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 提供班级管理接口（班级信息、教师/学生/课程关联）
 */
@Slf4j
@RestController
@RequestMapping("/api/class")
public class TrainingClassController {

    @Autowired
    private TrainingClassService trainingClassService;

    @Autowired
    private TeacherClassServiceImpl teacherClassService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 获取班级下的所有教师
     * @param classId 班级ID
     * @return 教师列表
     */
    @GetMapping("/{classId}/teachers")
    public Result<List<Teacher>> getTeachersByClassId(@PathVariable Long classId,
                                                      HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(teacherClassService.getTeachersByClassId(classId));
    }

    /**
     * 添加教师到班级
     * @param classId 班级ID
     * @param teacherId 教师ID
     * @return 是否添加成功
     */
    @PostMapping("/{classId}/teachers/{teacherId}")
    public Result<Boolean> addTeacherToClass(@PathVariable Long classId,
                                             @PathVariable Long teacherId,
                                             HttpServletRequest request) {
        authUtil.requireAdmin(request);
        return Result.success(teacherClassService.addTeacherToClass(classId, teacherId));
    }

    /**
     * 从班级移除教师
     * @param classId 班级ID
     * @param teacherId 教师ID
     * @return 是否移除成功
     */
    @DeleteMapping("/{classId}/teachers/{teacherId}")
    public Result<Boolean> removeTeacherFromClass(@PathVariable Long classId,
                                                  @PathVariable Long teacherId,
                                                  HttpServletRequest request) {
        authUtil.requireAdmin(request);
        return Result.success(teacherClassService.removeTeacherFromClass(classId, teacherId));
    }

    /**
     * 保存班级信息
     * @param trainingClass 班级信息
     * @return 是否保存成功
     */
    @PostMapping
    public Result<Boolean> saveClass(@RequestBody TrainingClass trainingClass,
                                     HttpServletRequest request) {
        authUtil.requireTeacher(request);
        boolean success = trainingClassService.saveClass(trainingClass);
        return success ? Result.success(true) : Result.error("保存班级失败");
    }

    /**
     * 更新班级信息
     * @param trainingClass 班级信息
     * @return 是否更新成功
     */
    @PutMapping
    public Result<Boolean> updateClass(@RequestBody TrainingClass trainingClass,
                                       HttpServletRequest request) {
        authUtil.requireClassTeacher(request, trainingClass.getId());
        boolean success = trainingClassService.updateClass(trainingClass);
        return success ? Result.success(true) : Result.error("更新班级失败");
    }

    /**
     * 删除班级
     * @param id 班级ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteClass(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireClassTeacher(request, id);
        boolean success = trainingClassService.deleteClass(id);
        return success ? Result.success(true) : Result.error("删除班级失败");
    }

    /**
     * 根据ID获取班级信息
     * @param id 班级ID
     * @return 班级信息
     */
    @GetMapping("/{id}")
    public Result<TrainingClass> getClassById(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        TrainingClass trainingClass = trainingClassService.getClassById(id);
        return Result.success(trainingClass);
    }
    /**
     * 获取班级列表
     * @param queryVO 查询参数
     * @return 班级列表
     */
    @GetMapping("/list")
    public Result<PageInfo<TrainingClass>> getClassList(ClassQueryVO queryVO,
                                                        HttpServletRequest request) {
        authUtil.requireTeacher(request);
        PageInfo<TrainingClass> pageInfo = trainingClassService.getClassList(queryVO);
        return Result.success(pageInfo);
    }
    /**
     * 获取所有班级
     * @return 所有班级列表
     */
    @GetMapping("/all")
    public Result<List<TrainingClass>> getAllClasses(HttpServletRequest request) {
        authUtil.requireTeacher(request);
        List<TrainingClass> classes = trainingClassService.getAllClasses();
        return Result.success(classes);
    }

    /**
     * 获取班级下的所有学生
     * @param classId 班级ID
     * @return 学生列表
     */
    @GetMapping("/{classId}/students")
    public Result<List<StudentVO>> getStudentsByClassId(@PathVariable Long classId,
                                                        HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(trainingClassService.getStudentsByClassId(classId));
    }
    /**
     * 获取班级下的所有可加入学生
     * @param classId 班级ID
     * @return 可加入学生列表
     */
    @GetMapping("/{classId}/available-students")
    public Result<List<StudentVO>> getAvailableStudentsForClass(@PathVariable Long classId,
                                                                HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(trainingClassService.getAvailableStudentsForClass(classId));
    }
    /**
     * 添加学生到班级
     * @param classId 班级ID
     * @param studentId 学生ID
     * @return 是否添加成功
     */
    @PostMapping("/{classId}/students/{studentId}")
    public Result<Boolean> addStudentToClass(@PathVariable Long classId, @PathVariable Long studentId,
                                             HttpServletRequest request) {
        authUtil.requireClassTeacher(request, classId);
        boolean success = trainingClassService.addStudentToClass(classId, studentId);
        return success ? Result.success(true) : Result.error("添加学生到班级失败");
    }
    /**
     * 批量加入学生：body 支持 {"studentIds":[1,2]} 或 {"ids":[1,2]}
     * @param classId 班级ID
     * @param body 包含学生ID列表的JSON对象
     * @return 成功添加的学生数量
     */
    @PostMapping("/{classId}/students/batch")
    public Result<Integer> batchAddStudents(@PathVariable Long classId,
                                           @RequestBody java.util.Map<String, Object> body,
                                           HttpServletRequest request) {
        authUtil.requireClassTeacher(request, classId);
        Object raw = body.containsKey("studentIds") ? body.get("studentIds")
                : body.containsKey("ids") ? body.get("ids") : body.get("stuIds");
        if (!(raw instanceof List<?> rawList) || rawList.isEmpty()) {
            throw new com.company.training.common.web.BusinessException(400, "studentIds 不能为空");
        }
        List<Long> stuIds = rawList.stream()
                .filter(java.util.Objects::nonNull)
                .map(item -> {
                    try {
                        return Long.valueOf(item.toString());
                    } catch (NumberFormatException e) {
                        log.warn("参数格式错误: {}", e.getMessage());
                        throw new com.company.training.common.web.BusinessException(400, "学生ID格式不正确: " + item);
                    }
                })
                .distinct()
                .toList();
        return Result.success(trainingClassService.addStudentsToClass(classId, stuIds));
    }
    /**
     * 从班级移除学生
     * @param classId 班级ID
     * @param studentId 学生ID
     * @return 是否移除成功
     */
    @DeleteMapping("/{classId}/students/{studentId}")
    public Result<Boolean> removeStudentFromClass(@PathVariable Long classId, @PathVariable Long studentId,
                                                  HttpServletRequest request) {
        authUtil.requireClassTeacher(request, classId);
        boolean success = trainingClassService.removeStudentFromClass(classId, studentId);
        return success ? Result.success(true) : Result.error("从班级移除学生失败");
    }

    /**
     * 获取班级下的所有课程
     * @param classId 班级ID
     * @return 课程列表
     */
    @GetMapping("/{classId}/courses")
    public Result<List<CourseVO>> getCoursesByClassId(@PathVariable Long classId,
                                                      HttpServletRequest request) {
        authUtil.requireTeacher(request);
        List<CourseVO> courses = trainingClassService.getCoursesByClassId(classId);
        return Result.success(courses);
    }
    /**
     * 获取班级下的所有可加入课程
     * @param classId 班级ID
     * @return 可加入课程列表
     */
    @GetMapping("/{classId}/available-courses")
    public Result<List<CourseVO>> getAvailableCoursesForClass(@PathVariable Long classId,
                                                              HttpServletRequest request) {
        authUtil.requireTeacher(request);
        List<CourseVO> courses = trainingClassService.getAvailableCoursesForClass(classId);
        return Result.success(courses);
    }
    /**
     * 分配课程到班级
     * @param classId 班级ID
     * @param courseId 课程ID
     * @return 是否分配成功
     */
    @PostMapping("/{classId}/courses/{courseId}")
    public Result<Boolean> addCourseToClass(@PathVariable Long classId, @PathVariable Long courseId,
                                            HttpServletRequest request) {
        authUtil.requireClassTeacher(request, classId);
        boolean success = trainingClassService.addCourseToClass(classId, courseId);
        return success ? Result.success(true) : Result.error("分配课程到班级失败");
    }
    /**
     * 从班级移除课程
     * @param classId 班级ID
     * @param courseId 课程ID
     * @return 是否移除成功
     */
    @DeleteMapping("/{classId}/courses/{courseId}")
    public Result<Boolean> removeCourseFromClass(@PathVariable Long classId, @PathVariable Long courseId,
                                                 HttpServletRequest request) {
        authUtil.requireClassTeacher(request, classId);
        boolean success = trainingClassService.removeCourseFromClass(classId, courseId);
        return success ? Result.success(true) : Result.error("从班级移除课程失败");
    }
}
