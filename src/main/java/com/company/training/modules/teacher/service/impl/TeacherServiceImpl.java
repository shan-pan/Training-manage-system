package com.company.training.modules.teacher.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.teacher.dto.TeacherProfileDTO;
import com.company.training.modules.teacher.dto.TeacherUserDTO;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.auth.entity.User;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.teacher.service.TeacherService;
import com.company.training.modules.teacher.vo.CurrentTeacherVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public List<Teacher> getAllTeachers() {
        return teacherMapper.selectAll();
    }
    
    @Override
    public CurrentTeacherVO getCurrentUserInfoForCurrentTeacher() {
        Long userId = authUtil.currentUserId();

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        Teacher teacher = teacherMapper.selectByUserId(userId);
        if (teacher == null) {
            throw new BusinessException(404, "教师信息不存在");
        }

        CurrentTeacherVO result = new CurrentTeacherVO();
        result.setId(teacher.getId());
        result.setUsername(user.getUsername());
        result.setTeaName(teacher.getTeaName());
        result.setPic(user.getPic());
        result.setCoursNum(teacher.getCoursNum());
        result.setRole(user.getRole());
        return result;
    }

    @Override
    public void updateProfileForCurrentTeacher(TeacherProfileDTO profileDTO) {
        Long userId = authUtil.currentUserId();

        if (profileDTO.getPic() != null) {
            User user = new User();
            user.setId(userId);
            user.setPic(profileDTO.getPic());
            userMapper.updateUserProfile(user);
        }

        if (profileDTO.getTeaName() != null) {
            Teacher teacher = teacherMapper.selectByUserId(userId);
            if (teacher != null) {
                teacher.setTeaName(profileDTO.getTeaName());
                teacherMapper.updateByPrimaryKey(teacher);
            }
        }
    }

    // 在TeacherServiceImpl中实现方法
    @Override
    public Teacher getTeacherById(Long id) {
        // 使用联表查询获取教师信息和头像
        Teacher teacher = teacherMapper.selectTeacherWithAvatar(id);
        if (teacher != null && teacher.getPic() != null) {
            // 确保头像路径正确
            String picPath = teacher.getPic();
            if (picPath.startsWith("/uploads/")) {
                // 头像路径已经是正确格式
                teacher.setPic(picPath);
            } else if (!picPath.startsWith("http")) {
                // 如果不是完整URL，添加uploads前缀
                teacher.setPic("/uploads/avatar/" + picPath);
            }
        }
        return teacher;
    }

    @Override
    @Transactional
    public Teacher createTeacherWithUser(TeacherUserDTO dto) {
        authUtil.requireAdmin();
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException("新增教师时密码不能为空");
        }
        if (userMapper.countByUsername(dto.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(0);
        user.setPic(dto.getPic());
        user.setCreateTime(now);
        user.setDeleted(0);
        user.setUpdateTime(now);
        if (userMapper.insert(user) <= 0 || user.getId() == null) {
            throw new BusinessException("创建教师账号失败");
        }

        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        teacher.setTeaName(dto.getTeaName());
        teacher.setCoursNum(dto.getCoursNum() != null ? dto.getCoursNum() : 0);
        if (teacherMapper.insert(teacher) <= 0 || teacher.getId() == null) {
            throw new BusinessException("创建教师信息失败");
        }

        teacher.setUsername(dto.getUsername());
        teacher.setPic(dto.getPic());
        log.info("创建教师: teacherId={}, username={}", teacher.getId(), dto.getUsername());
        return teacher;
    }

    @Override
    @Transactional
    public Teacher updateTeacher(Long id, TeacherUserDTO dto) {
        authUtil.requireSelfTeacher(id);
        Teacher teacher = teacherMapper.selectByPrimaryKey(id);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        User user = userMapper.findById(teacher.getUserId());
        if (user == null) {
            throw new BusinessException(404, "教师账号不存在");
        }

        if (dto.getUsername() != null && !dto.getUsername().isBlank()
                && !dto.getUsername().equals(user.getUsername())) {
            if (userMapper.countByUsername(dto.getUsername()) > 0) {
                throw new BusinessException("用户名已存在");
            }
            userMapper.updateUsername(user.getId(), dto.getUsername());
        }

        teacher.setTeaName(dto.getTeaName());
        teacher.setCoursNum(dto.getCoursNum());
        teacherMapper.updateByPrimaryKey(teacher);

        if (dto.getPic() != null) {
            User updateUser = new User();
            updateUser.setId(user.getId());
            updateUser.setPic(dto.getPic());
            userMapper.updateUserProfile(updateUser);
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            userMapper.updatePassword(user.getId(), passwordEncoder.encode(dto.getPassword()));
        }

        log.info("更新教师: teacherId={}, username={}", id, user.getUsername());
        return getTeacherAccount(id);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        authUtil.requireAdmin();
        Teacher teacher = teacherMapper.selectByPrimaryKey(id);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        if (courseMapper.countByTeacherId(id) > 0) {
            throw new BusinessException("该教师名下仍有课程，请先转移或删除课程后再删除教师");
        }
        teacherMapper.logicalDeleteByPrimaryKey(id);
        userMapper.logicalDeleteById(teacher.getUserId());
        log.info("删除教师: teacherId={}, userId={}", id, teacher.getUserId());
    }

    @Override
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        authUtil.requireSelfTeacher(id);
        Teacher teacher = teacherMapper.selectByPrimaryKey(id);
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在");
        }
        User user = userMapper.findById(teacher.getUserId());
        if (user == null) {
            throw new BusinessException(404, "教师账号不存在");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new BusinessException("新密码不能为空");
        }

        String stored = user.getPassword();
        boolean matches = stored != null
                && (passwordEncoder.matches(oldPassword == null ? "" : oldPassword, stored)
                    || (oldPassword != null && oldPassword.equals(stored)));
        if (!matches) {
            throw new BusinessException("旧密码不正确");
        }

        boolean success = userMapper.updatePassword(user.getId(), passwordEncoder.encode(newPassword)) > 0;
        log.info("修改教师密码: teacherId={}, userId={}, success={}", id, user.getId(), success);
        return success;
    }

    @Override
    public Teacher getTeacherAccount(Long id) {
        authUtil.requireSelfTeacher(id);
        return getTeacherById(id);
    }
}
