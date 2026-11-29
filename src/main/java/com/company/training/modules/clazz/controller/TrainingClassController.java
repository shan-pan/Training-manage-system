package com.company.training.modules.clazz.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.clazz.dto.BatchAddStudentsDTO;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.service.TrainingClassService;
import com.company.training.modules.clazz.service.impl.TeacherClassServiceImpl;
import com.company.training.modules.clazz.vo.ClassQueryVO;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.teacher.entity.Teacher;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供班级管理接口（班级信息、教师/学生/课程关联）
 */
@RestController
@RequestMapping("/api/class")
public class TrainingClassController {

    @Autowired
    private TrainingClassService trainingClassService;

    @Autowired
    private TeacherClassServiceImpl teacherClassService;

    /** 获取班级下的所有教师 */
    @GetMapping("/{classId}/teachers")
    public Result<List<Teacher>> getTeachersByClassId(@PathVariable Long classId) {
        return Result.success(teacherClassService.getTeachersByClassId(classId));
    }

    /** 添加教师到班级 */
    @PostMapping("/{classId}/teachers/{teacherId}")
    public Result<Boolean> addTeacherToClass(@PathVariable Long classId,
                                             @PathVariable Long teacherId) {
        return Result.success(teacherClassService.addTeacherToClass(classId, teacherId));
    }

    /** 从班级移除教师 */
    @DeleteMapping("/{classId}/teachers/{teacherId}")
    public Result<Boolean> removeTeacherFromClass(@PathVariable Long classId,
                                                  @PathVariable Long teacherId) {
        return Result.success(teacherClassService.removeTeacherFromClass(classId, teacherId));
    }

    /** 保存班级信息 */
    @PostMapping
    public Result<Boolean> saveClass(@RequestBody TrainingClass trainingClass) {
        return Result.success(trainingClassService.saveClass(trainingClass));
    }

    /** 更新班级信息 */
    @PutMapping
    public Result<Boolean> updateClass(@RequestBody TrainingClass trainingClass) {
        return Result.success(trainingClassService.updateClass(trainingClass));
    }

    /** 删除班级 */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteClass(@PathVariable Long id) {
        return Result.success(trainingClassService.deleteClass(id));
    }

    /** 根据ID获取班级信息 */
    @GetMapping("/{id}")
    public Result<TrainingClass> getClassById(@PathVariable Long id) {
        return Result.success(trainingClassService.getClassByIdForCurrentUser(id));
    }

    /** 获取班级列表 */
    @GetMapping("/list")
    public Result<PageInfo<TrainingClass>> getClassList(ClassQueryVO queryVO) {
        return Result.success(trainingClassService.getClassList(queryVO));
    }

    /** 获取所有班级 */
    @GetMapping("/all")
    public Result<List<TrainingClass>> getAllClasses() {
        return Result.success(trainingClassService.getAllClasses());
    }

    /** 获取班级下的所有学生 */
    @GetMapping("/{classId}/students")
    public Result<List<StudentVO>> getStudentsByClassId(@PathVariable Long classId) {
        return Result.success(trainingClassService.getStudentsByClassId(classId));
    }

    /** 获取班级下的所有可加入学生 */
    @GetMapping("/{classId}/available-students")
    public Result<List<StudentVO>> getAvailableStudentsForClass(@PathVariable Long classId) {
        return Result.success(trainingClassService.getAvailableStudentsForClass(classId));
    }

    /** 添加学生到班级 */
    @PostMapping("/{classId}/students/{studentId}")
    public Result<Boolean> addStudentToClass(@PathVariable Long classId,
                                             @PathVariable Long studentId) {
        return Result.success(trainingClassService.addStudentToClass(classId, studentId));
    }

    /** 批量加入学生 */
    @PostMapping("/{classId}/students/batch")
    public Result<Integer> batchAddStudents(@PathVariable Long classId,
                                            @Valid @RequestBody BatchAddStudentsDTO dto) {
        return Result.success(trainingClassService.addStudentsToClass(classId, dto.getStudentIds()));
    }

    /** 从班级移除学生 */
    @DeleteMapping("/{classId}/students/{studentId}")
    public Result<Boolean> removeStudentFromClass(@PathVariable Long classId,
                                                  @PathVariable Long studentId) {
        return Result.success(trainingClassService.removeStudentFromClass(classId, studentId));
    }

    /** 获取班级下的所有课程 */
    @GetMapping("/{classId}/courses")
    public Result<List<CourseVO>> getCoursesByClassId(@PathVariable Long classId) {
        return Result.success(trainingClassService.getCoursesByClassId(classId));
    }

    /** 获取班级下的所有可加入课程 */
    @GetMapping("/{classId}/available-courses")
    public Result<List<CourseVO>> getAvailableCoursesForClass(@PathVariable Long classId) {
        return Result.success(trainingClassService.getAvailableCoursesForClass(classId));
    }

    /** 分配课程到班级 */
    @PostMapping("/{classId}/courses/{courseId}")
    public Result<Boolean> addCourseToClass(@PathVariable Long classId,
                                            @PathVariable Long courseId) {
        return Result.success(trainingClassService.addCourseToClass(classId, courseId));
    }

    /** 从班级移除课程 */
    @DeleteMapping("/{classId}/courses/{courseId}")
    public Result<Boolean> removeCourseFromClass(@PathVariable Long classId,
                                                 @PathVariable Long courseId) {
        return Result.success(trainingClassService.removeCourseFromClass(classId, courseId));
    }
}
