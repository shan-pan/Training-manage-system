package com.company.training.modules.message.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.message.vo.MessageSummaryVO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.message.mapper.MessageMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
    @Autowired
    private AuthUtil authUtil;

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

    public List<MessageSummaryVO> summary(Long stuId, Long teaId) {
        return stuId != null ? messageMapper.summaryByStudent(stuId)
                : messageMapper.summaryByTeacher(teaId);
    }

    @Override
    public PageInfo<MessageSystem> pageForCurrentUser(Integer pageNum, Integer pageSize,
                                                      Integer type, Integer status) {
        Identity identity = identity();
        int page = pageNum != null && pageNum > 0 ? pageNum : 1;
        int size = pageSize != null && pageSize > 0 ? pageSize : 20;
        PageHelper.startPage(page, size);
        List<MessageSystem> list = page(identity.stuId(), identity.teaId(), type, status);
        return new PageInfo<>(list);
    }

    @Override
    public long unreadCountForCurrentUser() {
        Identity identity = identity();
        return unreadCount(identity.stuId(), identity.teaId());
    }

    @Override
    public List<MessageSummaryVO> summaryForCurrentUser() {
        Identity identity = identity();
        return summary(identity.stuId(), identity.teaId());
    }

    @Override
    public boolean markReadForCurrentUser(Long id) {
        Identity identity = identity();
        return markRead(id, identity.stuId(), identity.teaId()) > 0;
    }

    @Override
    public int markAllReadForCurrentUser() {
        Identity identity = identity();
        return markAllRead(identity.stuId(), identity.teaId());
    }

    @Override
    public boolean deleteForCurrentUser(Long id) {
        Identity identity = identity();
        return delete(id, identity.stuId(), identity.teaId()) > 0;
    }

    private Identity identity() {
        User user = authUtil.currentUser();
        if (user.getRole() != null && user.getRole() == 1) {
            return new Identity(authUtil.currentStudentId(), null);
        }
        if (user.getRole() != null && user.getRole() == 0) {
            return new Identity(null, authUtil.currentTeacherId());
        }
        throw new BusinessException(403, "当前账号不支持消息中心");
    }

    private record Identity(Long stuId, Long teaId) {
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
