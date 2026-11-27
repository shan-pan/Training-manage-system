package com.company.training.modules.teacher.service;

import com.company.training.modules.teacher.dto.TeacherUserDTO;
import com.company.training.modules.teacher.entity.Teacher;
import java.util.List;
import java.util.Map;

public interface TeacherService {
    List<Teacher> getAllTeachers();

    Map<String, Object> getCurrentUserInfo(String token);
    void updateProfile(String token, Map<String, Object> profileData);
    
    /**
     * 根据ID获取教师信息
     * @param id 教师ID
     * @return 教师信息
     */
    Teacher getTeacherById(Long id);

    // 教师账号管理
    Teacher createTeacherWithUser(TeacherUserDTO dto);

    Teacher updateTeacher(Long id, TeacherUserDTO dto);

    void deleteTeacher(Long id);

    boolean changePassword(Long id, String oldPassword, String newPassword);

    Teacher getTeacherAccount(Long id);
}