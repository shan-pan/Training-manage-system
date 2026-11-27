package com.company.training.modules.message.service;

import com.company.training.modules.message.entity.MessageSystem;

import java.util.List;
import java.util.Map;

public interface MessageService {
    void sendToStudent(Long stuId, Integer type, Long relevancyId, String content);
    void sendToTeacher(Long teaId, Integer type, Long relevancyId, String content);
    void sendToUser(Long userId, Integer type, Long relevancyId, String content);
    long unreadCount(Long stuId, Long teaId);
    List<MessageSystem> page(Long stuId, Long teaId, Integer type, Integer status);
    int markRead(Long id, Long stuId, Long teaId);
    int markAllRead(Long stuId, Long teaId);
    int delete(Long id, Long stuId, Long teaId);
    List<Map<String, Object>> summary(Long stuId, Long teaId);

}
