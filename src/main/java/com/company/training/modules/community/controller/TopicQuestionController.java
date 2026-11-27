package com.company.training.modules.community.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.entity.TopicQuestionCollection;
import com.company.training.modules.community.entity.TopicQuestionComment;
import com.company.training.common.web.Result;
import com.company.training.modules.community.vo.TopicQuestionVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.community.mapper.TopicQuestionCollectionMapper;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.community.service.TopicQuestionService;
import com.company.training.modules.community.service.impl.TopicQuestionCommentServiceImpl;
import com.company.training.common.security.AuthUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 提供话题问题接口（问题、点赞、收藏、采纳、评论）
 */
@Slf4j
@RestController
@RequestMapping("/api/topic-question")
public class TopicQuestionController {

    @Autowired
    private TopicQuestionService topicQuestionService;
    
    @Autowired
    private TopicQuestionCommentServiceImpl topicQuestionCommentService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private TopicQuestionCollectionMapper topicQuestionCollectionMapper;

    // 获取所有问题
    @GetMapping("/list")
    public Result<com.github.pagehelper.PageInfo<TopicQuestionVO>> getTopicQuestionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(topicQuestionService.getTopicQuestionPage(pageNum, pageSize));
    }

    // 根据ID获取问题详情
    @GetMapping("/{id}")
    public Result<TopicQuestion> getTopicQuestionById(@PathVariable Long id) {
        try {
            TopicQuestion topicQuestion = topicQuestionService.getTopicQuestionById(id);
            if (topicQuestion != null) {
                return Result.success(topicQuestion);
            } else {
                return Result.error("问题不存在");
            }
        } catch (Exception e) {
            log.warn("获取问题详情失败: {}", e.getMessage(), e);
            return Result.error("获取问题详情失败: " + e.getMessage());
        }
    }

    // 根据学生ID获取问题
    @GetMapping("/student/{stuId}")
    public Result<List<TopicQuestion>> getTopicQuestionByStudentId(@PathVariable Long stuId,
                                                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            List<TopicQuestion> list = topicQuestionService.getTopicQuestionByStudentId(stuId);
            return Result.success(list);
        } catch (Exception e) {
            log.warn("获取学生问题失败: {}", e.getMessage(), e);
            return Result.error("获取学生问题失败: " + e.getMessage());
        }
    }

    // 根据班级ID获取问题
    @GetMapping("/class/{classId}")
    public Result<List<TopicQuestion>> getTopicQuestionByClassId(@PathVariable Long classId) {
        try {
            List<TopicQuestion> list = topicQuestionService.getTopicQuestionByClassId(classId);
            return Result.success(list);
        } catch (Exception e) {
            log.warn("获取班级问题失败: {}", e.getMessage(), e);
            return Result.error("获取班级问题失败: " + e.getMessage());
        }
    }

    // 创建问题
    @PostMapping("/create")
    public Result<TopicQuestion> createTopicQuestion(@RequestBody TopicQuestion topicQuestion,
                                                     HttpServletRequest request) {
        authUtil.requireStudent(request);
        Long stuId = authUtil.currentStudentId(request);
        if (topicQuestion.getStuId() == null) {
            topicQuestion.setStuId(stuId);
        } else if (!stuId.equals(topicQuestion.getStuId())) {
            throw new BusinessException(403, "只能发布自己的问题");
        }
        topicQuestionService.createTopicQuestion(topicQuestion);
        return Result.success(topicQuestion);
    }

    // 更新问题
    @PutMapping("/update/{id}")
    public Result<Void> updateTopicQuestion(@PathVariable Long id, @RequestBody TopicQuestion topicQuestion,
                                            HttpServletRequest request) {
        verifyQuestionOwner(id, request);
        try {
            topicQuestion.setId(id);
            topicQuestionService.updateTopicQuestion(topicQuestion);
            return Result.success();
        } catch (Exception e) {
            log.warn("更新问题失败: {}", e.getMessage(), e);
            return Result.error("更新问题失败: " + e.getMessage());
        }
    }

    // 删除问题
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteTopicQuestion(@PathVariable Long id, HttpServletRequest request) {
        verifyQuestionOwner(id, request);
        try {
            topicQuestionService.deleteTopicQuestion(id);
            return Result.success();
        } catch (Exception e) {
            log.warn("删除问题失败: {}", e.getMessage(), e);
            return Result.error("删除问题失败: " + e.getMessage());
        }
    }

    // 点赞问题
    @PostMapping("/like/{id}")
    public Result<Void> likeTopicQuestion(@PathVariable Long id, @RequestParam Long stuId,
                                          HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            topicQuestionService.likeTopicQuestion(id, stuId);
            return Result.success();
        } catch (Exception e) {
            log.warn("点赞失败: {}", e.getMessage(), e);
            return Result.error("点赞失败: " + e.getMessage());
        }
    }

    // 收藏问题
    @PostMapping("/collect/{id}")
    public Result<Void> collectTopicQuestion(@PathVariable Long id, @RequestParam Long stuId,
                                             HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            topicQuestionService.collectTopicQuestion(id, stuId);
            return Result.success();
        } catch (Exception e) {
            log.warn("收藏失败: {}", e.getMessage(), e);
            return Result.error("收藏失败: " + e.getMessage());
        }
    }

    // 问题收藏状态
    @GetMapping("/{id}/collect/status/{stuId}")
    public Result<Map<String, Object>> collectStatus(@PathVariable Long id, @PathVariable Long stuId,
                                                     HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        TopicQuestionCollection collection = topicQuestionCollectionMapper.selectByStuIdAndQId(stuId, id);
        boolean collected = collection != null && collection.getCollection() != null
                && collection.getCollection() == 1;
        return Result.success(Map.of("collected", collected));
    }

    // 我收藏的问题列表
    @GetMapping("/collected")
    public Result<PageInfo<TopicQuestion>> collectedQuestions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(topicQuestionCollectionMapper.selectCollectedQuestions(stuId)));
    }

    // 获取问题类型列表
    @GetMapping("/types")
    public Result<List<String>> getQuestionTypes() {
        try {
            List<String> types = topicQuestionService.getQuestionTypes();
            return Result.success(types);
        } catch (Exception e) {
            log.warn("获取问题类型失败: {}", e.getMessage(), e);
            return Result.error("获取问题类型失败: " + e.getMessage());
        }
    }
    
    // 获取问题评论列表
    @GetMapping("/{id}/comments")
    public Result<List<TopicQuestionComment>> getQuestionComments(@PathVariable Long id) {
        try {
            List<TopicQuestionComment> comments = topicQuestionCommentService.getCommentsWithUserInfoByQuestionId(id);
            return Result.success(comments);
        } catch (Exception e) {
            log.warn("获取评论列表失败: {}", e.getMessage(), e);
            return Result.error("获取评论列表失败: " + e.getMessage());
        }
    }
    
    // 创建问题评论
    @PostMapping("/{id}/comments")
    public Result<TopicQuestionComment> createQuestionComment(@PathVariable Long id,
                                                              @RequestBody TopicQuestionComment comment,
                                                              HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        comment.setQId(id);
        comment.setUserId(user.getId());
        try {
            topicQuestionCommentService.createComment(comment);
            // 获取创建后的评论信息（包含用户信息）
            TopicQuestionComment createdComment = topicQuestionCommentService.getCommentWithUserInfoById(comment.getId());
            return Result.success(createdComment);
        } catch (Exception e) {
            log.warn("创建评论失败: {}", e.getMessage(), e);
            return Result.error("创建评论失败: " + e.getMessage());
        }
    }
    
    // 删除问题评论
    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteQuestionComment(@PathVariable Long commentId, HttpServletRequest request) {
        TopicQuestionComment comment = topicQuestionCommentService.getCommentWithUserInfoById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        authUtil.requireCommentOwnerOrTeacher(request, null, comment.getStuId());
        try {
            topicQuestionCommentService.deleteComment(commentId);
            return Result.success();
        } catch (Exception e) {
            log.warn("删除评论失败: {}", e.getMessage(), e);
            return Result.error("删除评论失败: " + e.getMessage());
        }
    }
    
    // 获取评论的回复列表
    @GetMapping("/comments/{commentId}/replies")
    public Result<List<TopicQuestionComment>> getCommentReplies(@PathVariable Long commentId) {
        try {
            List<TopicQuestionComment> replies = topicQuestionCommentService.getRepliesByParentId(commentId);
            return Result.success(replies);
        } catch (Exception e) {
            log.warn("获取回复失败: {}", e.getMessage(), e);
            return Result.error("获取回复失败: " + e.getMessage());
        }
    }
    
    // 评论点赞
    @PostMapping("/comments/{commentId}/like/{stuId}")
    public Result<Boolean> likeComment(@PathVariable Long commentId, @PathVariable Long stuId,
                                       HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        topicQuestionCommentService.likeComment(commentId, stuId);
        return Result.success(true);
    }

    // 取消评论点赞
    @DeleteMapping("/comments/{commentId}/like/{stuId}")
    public Result<Boolean> unlikeComment(@PathVariable Long commentId, @PathVariable Long stuId,
                                         HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        topicQuestionCommentService.unlikeComment(commentId, stuId);
        return Result.success(true);
    }

    // 评论点赞状态
    @GetMapping("/comments/{commentId}/like/status/{stuId}")
    public Result<Boolean> getCommentLikeStatus(@PathVariable Long commentId, @PathVariable Long stuId,
                                                HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(topicQuestionCommentService.isCommentLiked(commentId, stuId));
    }

    // 获取问题图片列表
    @GetMapping("/{id}/images")
    public Result<List<String>> getQuestionImages(@PathVariable Long id) {
        try {
            List<String> images = topicQuestionService.getQuestionImages(id);
            return Result.success(images);
        } catch (Exception e) {
            log.warn("获取问题图片失败: {}", e.getMessage(), e);
            return Result.error("获取问题图片失败: " + e.getMessage());
        }
    }

    // 为问题追加图片（前端先调 /api/upload/image，再提交 URL）
    @PostMapping("/{id}/images")
    public Result<List<String>> addQuestionImages(@PathVariable Long id,
                                                  @RequestBody Map<String, Object> body,
                                                  HttpServletRequest request) {
        verifyQuestionOwner(id, request);
        List<String> urls = new java.util.ArrayList<>();
        Object rawUrls = body.get("urls");
        if (rawUrls instanceof List<?> list) {
            for (Object item : list) {
                if (item != null) {
                    urls.add(item.toString());
                }
            }
        }
        Object rawUrl = body.get("url");
        if (rawUrl != null && !rawUrl.toString().isBlank()) {
            urls.add(rawUrl.toString());
        }
        if (urls.isEmpty()) {
            throw new BusinessException("请提供图片 URL");
        }
        topicQuestionService.addQuestionImages(id, urls);
        return Result.success(topicQuestionService.getQuestionImages(id));
    }

    // 删除问题图片
    @DeleteMapping("/images/{imageId}")
    public Result<Boolean> deleteQuestionImage(@PathVariable Long imageId,
                                               HttpServletRequest request) {
        Long qId = topicQuestionService.getQuestionIdByImageId(imageId);
        if (qId == null) {
            throw new BusinessException(404, "图片不存在");
        }
        verifyQuestionOwner(qId, request);
        topicQuestionService.deleteQuestionImage(imageId);
        return Result.success(true);
    }

    private void verifyQuestionOwner(Long questionId, HttpServletRequest request) {
        authUtil.requireStudent(request);
        TopicQuestion question = topicQuestionService.getTopicQuestionById(questionId);
        if (question == null) {
            throw new BusinessException(404, "问题不存在");
        }
        Student student = studentService.getStudentByUserId(authUtil.currentUserId(request));
        if (student == null || !student.getId().equals(question.getStuId())) {
            throw new BusinessException(403, "只能操作自己的问题");
        }
    }
    
    // 采纳问题
    @PutMapping("/{id}/adopt")
    public Result<Void> adoptQuestion(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            topicQuestionService.adoptQuestion(id);
            return Result.success();
        } catch (Exception e) {
            log.warn("采纳问题失败: {}", e.getMessage(), e);
            return Result.error("采纳问题失败: " + e.getMessage());
        }
    }

    // 取消采纳问题
    @PutMapping("/{id}/cancel-adopt")
    public Result<Void> cancelAdoptQuestion(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            topicQuestionService.cancelAdoptQuestion(id);
            return Result.success();
        } catch (Exception e) {
            log.warn("取消采纳失败: {}", e.getMessage(), e);
            return Result.error("取消采纳失败: " + e.getMessage());
        }
    }

    // 批量采纳问题
    @PutMapping("/batch-adopt")
    public Result<Void> batchAdoptQuestions(@RequestBody Map<String, List<Long>> body,
                                            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            List<Long> ids = body.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请提供要采纳的问题ID列表");
            }
            topicQuestionService.batchAdoptQuestions(ids);
            return Result.success();
        } catch (Exception e) {
            log.warn("批量采纳失败: {}", e.getMessage(), e);
            return Result.error("批量采纳失败: " + e.getMessage());
        }
    }

    // 不采纳问题
    @PutMapping("/{id}/reject")
    public Result<Void> rejectQuestion(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        try {
            topicQuestionService.rejectQuestion(id);
            return Result.success();
        } catch (Exception e) {
            log.warn("不采纳问题失败: {}", e.getMessage(), e);
            return Result.error("不采纳问题失败: " + e.getMessage());
        }
    }
}
