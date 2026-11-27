package com.company.training.modules.message.service.impl;

import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.message.mapper.MessageMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 站内信：message_system 唯一通知模型。
 * stu_id 是 student.id，tea_id 是 teacher.id，注意与 user.id 区分。
 */
@Slf4j
@Service
public class MessageServiceImpl implements MessageService {

    private static final int CONTENT_MAX = 200;

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private TeacherMapper teacherMapper;

    public void sendToStudent(Long stuId, Integer type, Long relevancyId, String content) {
        if (stuId == null) {
            return;
        }
        MessageSystem message = new MessageSystem();
        message.setStuId(stuId);
        fillCommon(message, type, relevancyId, content);
        messageMapper.insert(message);
        log.debug("发送学生消息: stuId={}, type={}, relevancyId={}", stuId, type, relevancyId);
    }

    public void sendToTeacher(Long teaId, Integer type, Long relevancyId, String content) {
        if (teaId == null) {
            return;
        }
        MessageSystem message = new MessageSystem();
        message.setTeaId(teaId);
        fillCommon(message, type, relevancyId, content);
        messageMapper.insert(message);
        log.debug("发送教师消息: teaId={}, type={}, relevancyId={}", teaId, type, relevancyId);
    }

    /** 按 user.id 自动识别学生/教师后投递 */
    public void sendToUser(Long userId, Integer type, Long relevancyId, String content) {
        if (userId == null) {
            return;
        }
        User user = userMapper.findById(userId);
        if (user == null || user.getRole() == null) {
            log.warn("消息接收用户不存在或角色为空: userId={}", userId);
            return;
        }
        if (user.getRole() == 1) {
            Student student = studentMapper.findByUserId(userId);
            if (student != null) {
                sendToStudent(student.getId(), type, relevancyId, content);
            }
        } else if (user.getRole() == 0) {
            Teacher teacher = teacherMapper.selectByUserId(userId);
            if (teacher != null) {
                sendToTeacher(teacher.getId(), type, relevancyId, content);
            }
        }
    }

    public long unreadCount(Long stuId, Long teaId) {
        return stuId != null ? messageMapper.countUnreadByStudent(stuId)
                : messageMapper.countUnreadByTeacher(teaId);
    }

    public List<MessageSystem> page(Long stuId, Long teaId, Integer type, Integer status) {
        return stuId != null
                ? messageMapper.selectPageByStudent(stuId, type, status)
                : messageMapper.selectPageByTeacher(teaId, type, status);
    }

    public int markRead(Long id, Long stuId, Long teaId) {
        return messageMapper.markRead(id, stuId, teaId);
    }

    public int markAllRead(Long stuId, Long teaId) {
        return stuId != null ? messageMapper.markAllReadByStudent(stuId)
                : messageMapper.markAllReadByTeacher(teaId);
    }

    public int delete(Long id, Long stuId, Long teaId) {
        return messageMapper.logicalDelete(id, stuId, teaId);
    }

    public List<Map<String, Object>> summary(Long stuId, Long teaId) {
        return stuId != null ? messageMapper.summaryByStudent(stuId)
                : messageMapper.summaryByTeacher(teaId);
    }

    private void fillCommon(MessageSystem message, Integer type, Long relevancyId, String content) {
        message.setRole(type != null ? type : 1);
        message.setRelevancyId(relevancyId != null ? relevancyId : 0L);
        String text = content == null ? "" : content;
        message.setContent(text.length() <= CONTENT_MAX ? text : text.substring(0, CONTENT_MAX));
        message.setStatus(0);
        message.setDeleted(0);
    }
}
