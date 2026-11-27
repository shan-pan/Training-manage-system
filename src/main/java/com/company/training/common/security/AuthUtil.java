package com.company.training.common.security;

import com.company.training.modules.auth.entity.User;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.clazz.mapper.TeacherClassMapper;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.common.web.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 基于 JwtAuthenticationFilter 写入的 request attribute 做当前用户/角色判断。
 * 只校验 token 有效性与角色/归属，不校验密码。
 */
@Slf4j
@Component
public class AuthUtil {

    public static final String ATTR_USER_ID = "userId";
    private static final int ROLE_TEACHER = 0;
    private static final int ROLE_STUDENT = 1;
    private static final int ROLE_ADMIN = 2;

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private TeacherMapper teacherMapper;
    @Autowired
    private StudentOrderMapper studentOrderMapper;
    @Autowired
    private StudentClassMapper studentClassMapper;
    @Autowired
    private TeacherClassMapper teacherClassMapper;

    /** 管理员角色为 2；也可以通过用户名白名单授予管理员权限 */
    @Value("${app.auth.admin-usernames:}")
    private String adminUsernames;

    public Long currentUserId(HttpServletRequest request) {
        Object value = request.getAttribute(ATTR_USER_ID);
        if (value instanceof Long id) {
            return id;
        }
        log.warn("未获取到登录用户: {} {}", request.getMethod(), request.getRequestURI());
        throw new BusinessException(401, "未获取到登录用户，请重新登录");
    }

    public User currentUser(HttpServletRequest request) {
        Long userId = currentUserId(request);
        User user = userMapper.findById(userId);
        if (user == null) {
            log.warn("登录用户不存在或已被删除: userId={}", userId);
            throw new BusinessException(401, "登录用户不存在或已被删除");
        }
        return user;
    }

    public boolean isAdmin(User user) {
        if (user == null) {
            return false;
        }
        if (user.getRole() != null && user.getRole() == ROLE_ADMIN) {
            return true;
        }
        if (adminUsernames == null || adminUsernames.isBlank()) {
            return false;
        }
        return Arrays.stream(adminUsernames.split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .anyMatch(name -> name.equals(user.getUsername()));
    }

    public void requireAdmin(HttpServletRequest request) {
        User user = currentUser(request);
        if (!isAdmin(user)) {
            log.warn("权限拒绝: userId={}, username={}, 需要管理员角色", user.getId(), user.getUsername());
            throw new BusinessException(403, "无权限访问管理功能");
        }
    }

    public void requireTeacher(HttpServletRequest request) {
        User user = currentUser(request);
        if (user.getRole() == null || user.getRole() != ROLE_TEACHER) {
            log.warn("权限拒绝: userId={}, role={}, 需要教师角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问教师端功能");
        }
    }

    public void requireStudent(HttpServletRequest request) {
        User user = currentUser(request);
        if (user.getRole() == null || user.getRole() != ROLE_STUDENT) {
            log.warn("权限拒绝: userId={}, role={}, 需要学生角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问学生端功能");
        }
    }

    /** 当前登录学生对应的 student.id */
    public Long currentStudentId(HttpServletRequest request) {
        User user = currentUser(request);
        if (user.getRole() == null || user.getRole() != ROLE_STUDENT) {
            log.warn("权限拒绝: userId={}, role={}, 需要学生角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问学生端功能");
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student == null) {
            log.warn("学生信息不存在: userId={}", user.getId());
            throw new BusinessException(403, "学生信息不存在");
        }
        return student.getId();
    }

    /**
     * 学生只能访问 stuId 对应的本人数据；教师可跨学生访问。
     */
    public void requireSelfOrTeacher(HttpServletRequest request, Long stuId) {
        User user = currentUser(request);
        if (user.getRole() != null && user.getRole() == ROLE_TEACHER) {
            return;
        }
        if (user.getRole() == null || user.getRole() != ROLE_STUDENT) {
            log.warn("权限拒绝: userId={}, role={}, 需要教师或学生身份", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问该学生的数据");
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student == null || !student.getId().equals(stuId)) {
            log.warn("越权访问: userId={}, studentId={}, targetStuId={}",
                    user.getId(), student == null ? null : student.getId(), stuId);
            throw new BusinessException(403, "只能访问自己的数据");
        }
    }

    /** 当前登录教师对应的 teacher.id */
    public Long currentTeacherId(HttpServletRequest request) {
        User user = currentUser(request);
        if (user.getRole() == null || user.getRole() != ROLE_TEACHER) {
            log.warn("权限拒绝: userId={}, role={}, 需要教师角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问教师端功能");
        }
        Teacher teacher = teacherMapper.selectByUserId(user.getId());
        if (teacher == null) {
            log.warn("教师信息不存在: userId={}", user.getId());
            throw new BusinessException(403, "教师信息不存在");
        }
        return teacher.getId();
    }

    /**
     * 教师只能操作自己的资料/密码；管理员可跨教师操作。
     */
    public void requireSelfTeacher(HttpServletRequest request, Long teacherId) {
        User user = currentUser(request);
        if (isAdmin(user)) {
            return;
        }
        if (user.getRole() == null || user.getRole() != ROLE_TEACHER) {
            log.warn("权限拒绝: userId={}, role={}, 需要教师角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问教师端功能");
        }
        Teacher teacher = teacherMapper.selectByUserId(user.getId());
        if (teacher == null || teacherId == null || !teacher.getId().equals(teacherId)) {
            log.warn("越权访问教师资料: userId={}, teacherId={}, targetTeacherId={}",
                    user.getId(), teacher == null ? null : teacher.getId(), teacherId);
            throw new BusinessException(403, "只能操作自己的教师资料");
        }
    }

    /**
     * 只有该班级绑定教师或管理员可以修改班级。
     * 新班级尚未绑定教师时，应使用 requireTeacher 创建，随后再绑定教师。
     */
    public void requireClassTeacher(HttpServletRequest request, Long classId) {
        User user = currentUser(request);
        if (isAdmin(user)) {
            return;
        }
        if (user.getRole() == null || user.getRole() != ROLE_TEACHER) {
            log.warn("权限拒绝: userId={}, role={}, 需要教师角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问教师端功能");
        }
        Teacher teacher = teacherMapper.selectByUserId(user.getId());
        if (teacher == null) {
            log.warn("教师信息不存在: userId={}", user.getId());
            throw new BusinessException(403, "教师信息不存在");
        }
        List<Teacher> teachers = teacherClassMapper.selectTeachersByClassId(classId);
        boolean bound = teachers != null && teachers.stream()
                .anyMatch(item -> item.getId() != null && item.getId().equals(teacher.getId()));
        if (!bound) {
            log.warn("权限拒绝: teacherId={} 未绑定班级 classId={}", teacher.getId(), classId);
            throw new BusinessException(403, "只能操作自己负责的班级");
        }
    }

    /**
     * 学生必须已购买课程或已通过班级获得该课程，才能学习/评价/报名实践。
     */
    public void requireCourseAccess(HttpServletRequest request, Long stuId, Long couId) {
        if (stuId == null || couId == null) {
            throw new BusinessException(400, "学生ID和课程ID不能为空");
        }
        User user = currentUser(request);
        if (isAdmin(user)) {
            return;
        }
        if (user.getRole() == null || user.getRole() != ROLE_STUDENT) {
            log.warn("权限拒绝: userId={}, role={}, 需要学生角色", user.getId(), user.getRole());
            throw new BusinessException(403, "无权限访问该课程");
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student == null || !student.getId().equals(stuId)) {
            log.warn("越权访问课程: userId={}, studentId={}, targetStuId={}",
                    user.getId(), student == null ? null : student.getId(), stuId);
            throw new BusinessException(403, "只能访问自己的课程");
        }

        boolean purchased = studentOrderMapper.selectOrderDetailByStuIdAndCourseId(stuId, couId) != null;
        boolean classCourse = studentClassMapper.countCourseForStudent(stuId, couId) > 0;
        if (!purchased && !classCourse) {
            log.warn("课程访问拒绝: stuId={}, couId={}, purchased={}, classCourse={}",
                    stuId, couId, purchased, classCourse);
            throw new BusinessException(403, "请先购买课程或加入对应班级");
        }
    }

    /**
     * 评论删除：作者本人或教师/管理员可操作。
     * 资讯评论传 authorUserId；话题评论传 authorStuId；另一个传 null。
     */
    public void requireCommentOwnerOrTeacher(HttpServletRequest request, Long authorUserId, Long authorStuId) {
        User user = currentUser(request);
        if (isAdmin(user) || (user.getRole() != null && user.getRole() == ROLE_TEACHER)) {
            return;
        }
        if (user.getRole() == null || user.getRole() != ROLE_STUDENT) {
            log.warn("权限拒绝: userId={}, role={}, 需要评论作者或教师", user.getId(), user.getRole());
            throw new BusinessException(403, "只能删除自己的评论");
        }
        if (authorUserId != null && authorUserId.equals(user.getId())) {
            return;
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student != null && authorStuId != null && authorStuId.equals(student.getId())) {
            return;
        }
        log.warn("越权删除评论: userId={}, authorUserId={}, authorStuId={}",
                user.getId(), authorUserId, authorStuId);
        throw new BusinessException(403, "只能删除自己的评论");
    }
}
