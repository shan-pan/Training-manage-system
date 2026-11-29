package com.company.training.modules.teacher.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.service.impl.TeacherClassServiceImpl;
import com.company.training.modules.teacher.dto.ChangePasswordDTO;
import com.company.training.modules.teacher.dto.TeacherProfileDTO;
import com.company.training.modules.teacher.dto.TeacherUserDTO;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.teacher.service.TeacherService;
import com.company.training.modules.teacher.vo.CurrentTeacherVO;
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
 * 提供教师信息与教师端接口。
 */
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private TeacherClassServiceImpl teacherClassService;

    @GetMapping("/{teacherId}/classes")
    public Result<List<TrainingClass>> getTeacherClasses(@PathVariable Long teacherId) {
        return Result.success(teacherClassService.getClassesByTeacherId(teacherId));
    }

    @PostMapping
    public Result<Teacher> createTeacher(@Valid @RequestBody TeacherUserDTO dto) {
        return Result.success(teacherService.createTeacherWithUser(dto));
    }

    @PutMapping("/{id}")
    public Result<Teacher> updateTeacher(@PathVariable Long id,
                                         @RequestBody TeacherUserDTO dto) {
        return Result.success(teacherService.updateTeacher(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return Result.success(true);
    }

    @PutMapping("/{id}/password")
    public Result<Boolean> changePassword(@PathVariable Long id,
                                          @Valid @RequestBody ChangePasswordDTO dto) {
        return Result.success(teacherService.changePassword(
                id, dto.getOldPassword(), dto.getNewPassword()));
    }

    @GetMapping("/{id}/account")
    public Result<Teacher> getTeacherAccount(@PathVariable Long id) {
        return Result.success(teacherService.getTeacherAccount(id));
    }

    @GetMapping("/list")
    public Result<List<Teacher>> getTeacherList() {
        return Result.success(teacherService.getAllTeachers());
    }

    /** 获取当前用户信息 */
    @GetMapping("/current")
    public Result<CurrentTeacherVO> getCurrentUserInfo() {
        return Result.success(teacherService.getCurrentUserInfoForCurrentTeacher());
    }

    /** 更新个人信息 */
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestBody TeacherProfileDTO dto) {
        teacherService.updateProfileForCurrentTeacher(dto);
        return Result.success("更新成功");
    }

    /** 根据教师 ID 获取教师信息 */
    @GetMapping("/{id}")
    public Result<Teacher> getTeacherById(@PathVariable Long id) {
        return Result.success(teacherService.getTeacherById(id));
    }
}
