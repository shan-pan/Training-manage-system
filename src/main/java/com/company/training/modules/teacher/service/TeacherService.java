package com.company.training.modules.teacher.service;

import com.company.training.modules.teacher.dto.TeacherProfileDTO;
import com.company.training.modules.teacher.dto.TeacherUserDTO;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.teacher.vo.CurrentTeacherVO;

import java.util.List;

public interface TeacherService {
    List<Teacher> getAllTeachers();

    /** 当前登录教师信息 */
    CurrentTeacherVO getCurrentUserInfoForCurrentTeacher();

    /** 当前登录教师更新个人资料 */
    void updateProfileForCurrentTeacher(TeacherProfileDTO profileDTO);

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
