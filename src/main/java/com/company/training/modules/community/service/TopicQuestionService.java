package com.company.training.modules.community.service;

import com.company.training.modules.community.dto.QuestionImagesDTO;
import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.vo.TopicQuestionVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface TopicQuestionService {
    // 查询所有问题
    List<TopicQuestion> getTopicQuestionList();
    // 分页查询所有问题
    List<TopicQuestion> getTopicQuestionList(Integer pageNum, Integer pageSize);
    // 分页查询所有问题
    PageInfo<TopicQuestionVO> getTopicQuestionPage(Integer pageNum, Integer pageSize);
    // 根据主键查询问题
    TopicQuestion getTopicQuestionById(Long id);
    // 根据学生ID查询所有问题
    List<TopicQuestion> getTopicQuestionByStudentId(Long stuId);
    // 根据班级ID查询所有问题
    List<TopicQuestion> getTopicQuestionByClassId(Long classId);
    // 创建问题
    void createTopicQuestion(TopicQuestion topicQuestion);
    // 更新问题
    void updateTopicQuestion(TopicQuestion topicQuestion);
    // 删除问题
    void deleteTopicQuestion(Long id);
    // 点赞问题
    void likeTopicQuestion(Long id, Long stuId);
    // 收藏问题
    void collectTopicQuestion(Long id, Long stuId);
    // 查询所有问题类型
    List<String> getQuestionTypes();
    // 根据问题ID查询所有图片URL
    List<String> getQuestionImages(Long qId);
    // 添加问题图片
    void addQuestionImages(Long qId, List<String> urls);
    // 删除问题图片
    void deleteQuestionImage(Long imageId);
    // 根据图片ID查询问题ID
    Long getQuestionIdByImageId(Long imageId);
    // 采纳问题
    void adoptQuestion(Long id);
    // 取消采纳问题
    void cancelAdoptQuestion(Long id);
    // 批量采纳问题
    void batchAdoptQuestions(List<Long> ids);
    // 不采纳问题
    void rejectQuestion(Long id);

    // -------------------- Controller 用例 --------------------

    /** 问题收藏状态（本人或教师） */
    boolean getCollectStatus(Long qId, Long stuId);

    /** 我收藏的问题分页（当前学生） */
    PageInfo<TopicQuestion> getMyCollectedQuestionsPage(Integer pageNum, Integer pageSize);

    /** 当前学生为问题追加图片，返回最新图片列表 */
    List<String> addQuestionImagesForCurrentUser(Long qId, QuestionImagesDTO dto);
}