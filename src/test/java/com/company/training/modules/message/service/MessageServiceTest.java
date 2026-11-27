package com.company.training.modules.message.service;

import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.message.mapper.MessageMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.message.service.impl.MessageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageMapper messageMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private TeacherMapper teacherMapper;
    @InjectMocks
    private MessageServiceImpl messageService;

    @Test
    void sendToStudentWritesUnreadMessage() {
        messageService.sendToStudent(1002L, 3, 2L, "你的问题已被采纳");

        ArgumentCaptor<MessageSystem> captor = ArgumentCaptor.forClass(MessageSystem.class);
        verify(messageMapper).insert(captor.capture());
        MessageSystem message = captor.getValue();
        assertEquals(1002L, message.getStuId());
        assertEquals(3, message.getRole());
        assertEquals(2L, message.getRelevancyId());
        assertEquals(0, message.getStatus());
        assertEquals("你的问题已被采纳", message.getContent());
    }

    @Test
    void sendToUserResolvesStudentIdFromUserId() {
        User user = new User();
        user.setId(1002L);
        user.setRole(1);
        Student student = new Student();
        student.setId(1002L);
        when(userMapper.findById(1002L)).thenReturn(user);
        when(studentMapper.findByUserId(1002L)).thenReturn(student);

        messageService.sendToUser(1002L, 1, 0L, "回复通知");

        ArgumentCaptor<MessageSystem> captor = ArgumentCaptor.forClass(MessageSystem.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals(1002L, captor.getValue().getStuId());
    }

    @Test
    void sendToUserResolvesTeacherIdFromUserId() {
        User user = new User();
        user.setId(2001L);
        user.setRole(0);
        Teacher teacher = new Teacher();
        teacher.setId(2001L);
        when(userMapper.findById(2001L)).thenReturn(user);
        when(teacherMapper.selectByUserId(2001L)).thenReturn(teacher);

        messageService.sendToUser(2001L, 1, 0L, "教师通知");

        ArgumentCaptor<MessageSystem> captor = ArgumentCaptor.forClass(MessageSystem.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals(2001L, captor.getValue().getTeaId());
    }

    @Test
    void unreadCountDelegatesByRecipientType() {
        when(messageMapper.countUnreadByStudent(1002L)).thenReturn(3L);

        assertEquals(3L, messageService.unreadCount(1002L, null));
    }
}
