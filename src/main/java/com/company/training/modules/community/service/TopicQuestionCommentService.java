package com.company.training.modules.community.service;

import com.company.training.modules.community.entity.TopicQuestionComment;

import java.util.List;

public interface TopicQuestionCommentService {
    // 根据问题ID获取评论列表
    List<TopicQuestionComment> getCommentsByQuestionId(Long qId);
    // 根据问题ID获取带用户信息的评论列表
    List<TopicQuestionComment> getCommentsWithUserInfoByQuestionId(Long qId);
    // 创建评论
    void createComment(TopicQuestionComment comment);
    // 当前登录用户创建评论，返回带用户信息的评论
    TopicQuestionComment createCommentForCurrentUser(Long qId, TopicQuestionComment comment);
    // 删除评论
    void deleteComment(Long commentId);
    // 点赞评论
    void likeComment(Long commentId, Long stuId);
    // 取消点赞评论
    void unlikeComment(Long commentId, Long stuId);
    // 查询学生是否已点赞该评论
    boolean isCommentLiked(Long commentId, Long stuId);
    // 采纳评论
    void adoptComment(Long commentId);
    // 根据评论ID获取带用户信息的评论
    TopicQuestionComment getCommentWithUserInfoById(Long commentId);
    // 根据父评论ID获取回复列表
    List<TopicQuestionComment> getRepliesByParentId(Long parentId);
}
