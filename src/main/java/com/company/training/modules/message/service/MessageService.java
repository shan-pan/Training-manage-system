package com.company.training.modules.message.service;

import com.company.training.modules.message.entity.MessageSystem;
import com.company.training.modules.message.vo.MessageSummaryVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface MessageService {
    void sendToStudent(Long stuId, Integer type, Long relevancyId, String content);
    void sendToTeacher(Long teaId, Integer type, Long relevancyId, String content);
    void sendToUser(Long userId, Integer type, Long relevancyId, String content);
    long unreadCount(Long stuId, Long teaId);
    List<MessageSystem> page(Long stuId, Long teaId, Integer type, Integer status);
    int markRead(Long id, Long stuId, Long teaId);
    int markAllRead(Long stuId, Long teaId);
    int delete(Long id, Long stuId, Long teaId);
    List<MessageSummaryVO> summary(Long stuId, Long teaId);

    // -------------------- Controller 用例：当前登录人 --------------------

    PageInfo<MessageSystem> pageForCurrentUser(Integer pageNum, Integer pageSize,
                                               Integer type, Integer status);

    long unreadCountForCurrentUser();

    List<MessageSummaryVO> summaryForCurrentUser();

    boolean markReadForCurrentUser(Long id);

    int markAllReadForCurrentUser();

    boolean deleteForCurrentUser(Long id);
}
