package com.company.training.modules.community.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.community.entity.TopicQuestionComment;
import com.company.training.modules.community.service.TopicQuestionCommentService;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.community.mapper.TopicQuestionCommentMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class TopicQuestionCommentServiceImpl implements TopicQuestionCommentService {

    @Autowired
    private TopicQuestionCommentMapper topicQuestionCommentMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private AuthUtil authUtil;

    // 根据问题ID获取评论列表
    public List<TopicQuestionComment> getCommentsByQuestionId(Long qId) {
        return topicQuestionCommentMapper.getCommentsWithUserInfoByQuestionId(qId);
    }
    
    // 根据问题ID获取带用户信息的评论列表
    public List<TopicQuestionComment> getCommentsWithUserInfoByQuestionId(Long qId) {
        return topicQuestionCommentMapper.getCommentsWithUserInfoByQuestionId(qId);
    }

    // 创建评论
    public void createComment(TopicQuestionComment comment) {
        // 如果前端传入了userId，需要根据用户类型设置stuId或teaId
        if (comment.getUserId() != null) {
            // 先查找是否为学生
            Student student = studentMapper.findByUserId(comment.getUserId());
            if (student != null) {
                comment.setStuId(student.getId());
                comment.setTeaId(null);
            } else {
                // 如果不是学生，查找是否为教师
                Teacher teacher = teacherMapper.selectByUserId(comment.getUserId());
                if (teacher != null) {
                    comment.setTeaId(teacher.getId());
                    comment.setStuId(null);
                }
            }
        }
        
        comment.setCreateTime(new Date());
        comment.setUpdateTime(new Date());
        comment.setDeleted(0);
        comment.setHasAdopt(0);
        comment.setLikeNum(0);
        
        // 设置默认值以避免 NOT NULL 约束错误
        // 注意：如果前端传了具体值（非null），则保持原值；只有null时才设为0
        if (comment.getAtId() == null) {
            comment.setAtId(0L); // 0表示未@任何人
        }
        if (comment.getParentCommentsId() == null) {
            comment.setParentCommentsId(0L); // 0表示一级评论
        }
        
        topicQuestionCommentMapper.insertComment(comment);
        log.info("创建话题评论: commentId={}, questionId={}, stuId={}, teaId={}",
                comment.getId(), comment.getQId(), comment.getStuId(), comment.getTeaId());
    }

    public TopicQuestionComment createCommentForCurrentUser(Long qId, TopicQuestionComment comment) {
        comment.setQId(qId);
        comment.setUserId(authUtil.currentUser().getId());
        createComment(comment);
        return getCommentWithUserInfoById(comment.getId());
    }

    // 删除评论
    public void deleteComment(Long commentId) {
        TopicQuestionComment comment = topicQuestionCommentMapper.getCommentWithUserInfoById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        authUtil.requireCommentOwnerOrTeacher(null, comment.getStuId());
        topicQuestionCommentMapper.deleteComment(commentId);
        log.info("删除话题评论: commentId={}", commentId);
    }

    // 点赞评论：按学生记录状态，避免重复点赞导致计数漂移
    @Transactional
    public void likeComment(Long commentId, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        Integer current = topicQuestionCommentMapper.selectCommentLike(stuId, commentId);
        if (current == null) {
            topicQuestionCommentMapper.upsertCommentLike(stuId, commentId, 1);
            topicQuestionCommentMapper.likeComment(commentId);
        } else if (current == 0) {
            topicQuestionCommentMapper.upsertCommentLike(stuId, commentId, 1);
            topicQuestionCommentMapper.likeComment(commentId);
        }
    }

    // 取消点赞评论
    @Transactional
    public void unlikeComment(Long commentId, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        Integer current = topicQuestionCommentMapper.selectCommentLike(stuId, commentId);
        if (current != null && current == 1) {
            topicQuestionCommentMapper.upsertCommentLike(stuId, commentId, 0);
            topicQuestionCommentMapper.unlikeComment(commentId);
        }
    }

    // 查询学生是否已点赞该评论
    public boolean isCommentLiked(Long commentId, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return Integer.valueOf(1).equals(topicQuestionCommentMapper.selectCommentLike(stuId, commentId));
    }

    // 采纳评论
    public void adoptComment(Long commentId) {
        topicQuestionCommentMapper.adoptComment(commentId);
        log.info("采纳话题评论: commentId={}", commentId);
    }
    
    // 根据评论ID获取带用户信息的评论
    public TopicQuestionComment getCommentWithUserInfoById(Long commentId) {
        return topicQuestionCommentMapper.getCommentWithUserInfoById(commentId);
    }
    
    // 根据父评论ID获取回复列表
    public List<TopicQuestionComment> getRepliesByParentId(Long parentId) {
        return topicQuestionCommentMapper.getRepliesByParentId(parentId);
    }
}

