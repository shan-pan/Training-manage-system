package com.company.training.common.security;

import com.company.training.common.web.BusinessException;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.clazz.mapper.TeacherClassMapper;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUtilTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private TeacherMapper teacherMapper;
    @Mock
    private StudentOrderMapper studentOrderMapper;
    @Mock
    private StudentClassMapper studentClassMapper;
    @Mock
    private TeacherClassMapper teacherClassMapper;

    @InjectMocks
    private AuthUtil authUtil;

    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        request.setAttribute(AuthUtil.ATTR_USER_ID, 100L);
        ReflectionTestUtils.setField(authUtil, "adminUsernames", "");
    }

    @Test
    void requireAdminAllowsRole2() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 2, "admin"));

        assertDoesNotThrow(() -> authUtil.requireAdmin(request));
    }

    @Test
    void requireAdminAllowsConfiguredUsername() {
        ReflectionTestUtils.setField(authUtil, "adminUsernames", "boss, admin2");
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "boss"));

        assertDoesNotThrow(() -> authUtil.requireAdmin(request));
    }

    @Test
    void requireAdminRejectsTeacher() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authUtil.requireAdmin(request));
        assertEquals(403, ex.getCode());
    }

    @Test
    void requireSelfTeacherAllowsSelf() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));
        when(teacherMapper.selectByUserId(100L)).thenReturn(teacher(300L, 100L));

        assertDoesNotThrow(() -> authUtil.requireSelfTeacher(request, 300L));
    }

    @Test
    void requireSelfTeacherRejectsOther() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));
        when(teacherMapper.selectByUserId(100L)).thenReturn(teacher(300L, 100L));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authUtil.requireSelfTeacher(request, 301L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void requireCourseAccessAllowsPurchasedCourse() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 1, "student1"));
        when(studentMapper.findByUserId(100L)).thenReturn(student(400L, 100L));
        when(studentOrderMapper.selectOrderDetailByStuIdAndCourseId(400L, 6001L))
                .thenReturn(new StudentOrderDetail());

        assertDoesNotThrow(() -> authUtil.requireCourseAccess(request, 400L, 6001L));
    }

    @Test
    void requireCourseAccessAllowsClassCourse() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 1, "student1"));
        when(studentMapper.findByUserId(100L)).thenReturn(student(400L, 100L));
        when(studentOrderMapper.selectOrderDetailByStuIdAndCourseId(400L, 6001L)).thenReturn(null);
        when(studentClassMapper.countCourseForStudent(400L, 6001L)).thenReturn(1);

        assertDoesNotThrow(() -> authUtil.requireCourseAccess(request, 400L, 6001L));
    }

    @Test
    void requireCourseAccessRejectsWithoutPurchaseOrClass() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 1, "student1"));
        when(studentMapper.findByUserId(100L)).thenReturn(student(400L, 100L));
        when(studentOrderMapper.selectOrderDetailByStuIdAndCourseId(400L, 6001L)).thenReturn(null);
        when(studentClassMapper.countCourseForStudent(400L, 6001L)).thenReturn(0);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authUtil.requireCourseAccess(request, 400L, 6001L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void requireClassTeacherAllowsBoundTeacher() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));
        when(teacherMapper.selectByUserId(100L)).thenReturn(teacher(300L, 100L));
        when(teacherClassMapper.selectTeachersByClassId(9001L))
                .thenReturn(List.of(teacher(300L, 100L)));

        assertDoesNotThrow(() -> authUtil.requireClassTeacher(request, 9001L));
    }

    @Test
    void requireClassTeacherRejectsUnboundTeacher() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));
        when(teacherMapper.selectByUserId(100L)).thenReturn(teacher(300L, 100L));
        when(teacherClassMapper.selectTeachersByClassId(9001L))
                .thenReturn(List.of(teacher(301L, 101L)));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authUtil.requireClassTeacher(request, 9001L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void commentOwnerCanDeleteInformationComment() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 1, "student1"));

        assertDoesNotThrow(() -> authUtil.requireCommentOwnerOrTeacher(request, 100L, null));
    }

    @Test
    void teacherCanDeleteAnyComment() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 0, "teacher1"));

        assertDoesNotThrow(() -> authUtil.requireCommentOwnerOrTeacher(request, 200L, null));
    }

    @Test
    void otherStudentCannotDeleteComment() {
        when(userMapper.findById(100L)).thenReturn(user(100L, 1, "student1"));
        when(studentMapper.findByUserId(100L)).thenReturn(student(400L, 100L));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authUtil.requireCommentOwnerOrTeacher(request, 200L, 401L));
        assertEquals(403, ex.getCode());
    }

    private User user(Long id, int role, String username) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setUsername(username);
        return user;
    }

    private Student student(Long id, Long userId) {
        Student student = new Student();
        student.setId(id);
        student.setUserId(userId);
        return student;
    }

    private Teacher teacher(Long id, Long userId) {
        Teacher teacher = new Teacher();
        teacher.setId(id);
        teacher.setUserId(userId);
        return teacher;
    }
}
