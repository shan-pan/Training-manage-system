package com.company.training.modules.teacher.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.teacher.dto.TeacherUserDTO;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.clazz.service.impl.TeacherClassServiceImpl;
import com.company.training.modules.teacher.service.TeacherService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 提供教师信息与教师端接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private TeacherClassServiceImpl teacherClassService;

    @GetMapping("/{teacherId}/classes")
    public Result<List<TrainingClass>> getTeacherClasses(@PathVariable Long teacherId) {
        return Result.success(teacherClassService.getClassesByTeacherId(teacherId));
    }

    @PostMapping
    public Result<Teacher> createTeacher(@Valid @RequestBody TeacherUserDTO dto,
                                         HttpServletRequest request) {
        authUtil.requireAdmin(request);
        return Result.success(teacherService.createTeacherWithUser(dto));
    }

    @PutMapping("/{id}")
    public Result<Teacher> updateTeacher(@PathVariable Long id,
                                         @RequestBody TeacherUserDTO dto,
                                         HttpServletRequest request) {
        authUtil.requireSelfTeacher(request, id);
        return Result.success(teacherService.updateTeacher(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteTeacher(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireAdmin(request);
        teacherService.deleteTeacher(id);
        return Result.success(true);
    }

    @PutMapping("/{id}/password")
    public Result<Boolean> changePassword(@PathVariable Long id,
                                          @RequestBody Map<String, String> body,
                                          HttpServletRequest request) {
        authUtil.requireSelfTeacher(request, id);
        return Result.success(teacherService.changePassword(
                id, body.get("oldPassword"), body.get("newPassword")));
    }

    @GetMapping("/{id}/account")
    public Result<Teacher> getTeacherAccount(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireSelfTeacher(request, id);
        return Result.success(teacherService.getTeacherAccount(id));
    }

    @GetMapping("/list")
    public Result<List<Teacher>> getTeacherList() {
        List<Teacher> teachers = teacherService.getAllTeachers();
        return Result.success(teachers);
    }
    
    // 获取当前用户信息
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentUserInfo(@RequestHeader("Authorization") String token,
                                                          HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            Map<String, Object> userInfo = teacherService.getCurrentUserInfo(token);
            return Result.success(userInfo);
        } catch (Exception e) {
            log.warn("获取用户信息失败: {}", e.getMessage(), e);
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }
    
    // 更新个人信息
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestHeader("Authorization") String token,
                                       @RequestBody Map<String, Object> profileData,
                                       HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            teacherService.updateProfile(token, profileData);
            return Result.success("更新成功");
        } catch (Exception e) {
            log.warn("更新失败: {}", e.getMessage(), e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }
    
    // 根据教师 ID 获取教师信息
    @GetMapping("/{id}")
    public Result<Teacher> getTeacherById(@PathVariable Long id) {
        Teacher teacher = teacherService.getTeacherById(id);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        return Result.success(teacher);
    }
}
