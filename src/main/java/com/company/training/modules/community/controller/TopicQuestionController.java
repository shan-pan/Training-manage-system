package com.company.training.modules.community.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.community.dto.BatchAdoptDTO;
import com.company.training.modules.community.dto.QuestionImagesDTO;
import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.entity.TopicQuestionComment;
import com.company.training.modules.community.service.TopicQuestionCommentService;
import com.company.training.modules.community.service.TopicQuestionService;
import com.company.training.modules.community.vo.QuestionCollectStatusVO;
import com.company.training.modules.community.vo.TopicQuestionVO;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供话题问题接口（问题、点赞、收藏、采纳、评论）
 */
@RestController
@RequestMapping("/api/topic-question")
public class TopicQuestionController {

    @Autowired
    private TopicQuestionService topicQuestionService;

    @Autowired
    private TopicQuestionCommentService topicQuestionCommentService;

    /** 获取所有问题 */
    @GetMapping("/list")
    public Result<PageInfo<TopicQuestionVO>> getTopicQuestionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(topicQuestionService.getTopicQuestionPage(pageNum, pageSize));
    }

    /** 根据ID获取问题详情 */
    @GetMapping("/{id}")
    public Result<TopicQuestion> getTopicQuestionById(@PathVariable Long id) {
        return Result.success(topicQuestionService.getTopicQuestionById(id));
    }

    /** 根据学生ID获取问题 */
    @GetMapping("/student/{stuId}")
    public Result<List<TopicQuestion>> getTopicQuestionByStudentId(@PathVariable Long stuId) {
        return Result.success(topicQuestionService.getTopicQuestionByStudentId(stuId));
    }

    /** 根据班级ID获取问题 */
    @GetMapping("/class/{classId}")
    public Result<List<TopicQuestion>> getTopicQuestionByClassId(@PathVariable Long classId) {
        return Result.success(topicQuestionService.getTopicQuestionByClassId(classId));
    }

    /** 创建问题 */
    @PostMapping("/create")
    public Result<TopicQuestion> createTopicQuestion(@RequestBody TopicQuestion topicQuestion) {
        topicQuestionService.createTopicQuestion(topicQuestion);
        return Result.success(topicQuestion);
    }

    /** 更新问题 */
    @PutMapping("/update/{id}")
    public Result<Void> updateTopicQuestion(@PathVariable Long id,
                                            @RequestBody TopicQuestion topicQuestion) {
        topicQuestion.setId(id);
        topicQuestionService.updateTopicQuestion(topicQuestion);
        return Result.success();
    }

    /** 删除问题 */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteTopicQuestion(@PathVariable Long id) {
        topicQuestionService.deleteTopicQuestion(id);
        return Result.success();
    }

    /** 点赞问题 */
    @PostMapping("/like/{id}")
    public Result<Void> likeTopicQuestion(@PathVariable Long id, @RequestParam Long stuId) {
        topicQuestionService.likeTopicQuestion(id, stuId);
        return Result.success();
    }

    /** 收藏问题 */
    @PostMapping("/collect/{id}")
    public Result<Void> collectTopicQuestion(@PathVariable Long id, @RequestParam Long stuId) {
        topicQuestionService.collectTopicQuestion(id, stuId);
        return Result.success();
    }

    /** 问题收藏状态 */
    @GetMapping("/{id}/collect/status/{stuId}")
    public Result<QuestionCollectStatusVO> collectStatus(@PathVariable Long id,
                                                         @PathVariable Long stuId) {
        QuestionCollectStatusVO data = new QuestionCollectStatusVO();
        data.setCollected(topicQuestionService.getCollectStatus(id, stuId));
        return Result.success(data);
    }

    /** 我收藏的问题列表 */
    @GetMapping("/collected")
    public Result<PageInfo<TopicQuestion>> collectedQuestions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(topicQuestionService.getMyCollectedQuestionsPage(pageNum, pageSize));
    }

    /** 获取问题类型列表 */
    @GetMapping("/types")
    public Result<List<String>> getQuestionTypes() {
        return Result.success(topicQuestionService.getQuestionTypes());
    }

    /** 获取问题评论列表 */
    @GetMapping("/{id}/comments")
    public Result<List<TopicQuestionComment>> getQuestionComments(@PathVariable Long id) {
        return Result.success(topicQuestionCommentService.getCommentsWithUserInfoByQuestionId(id));
    }

    /** 创建问题评论 */
    @PostMapping("/{id}/comments")
    public Result<TopicQuestionComment> createQuestionComment(
            @PathVariable Long id,
            @RequestBody TopicQuestionComment comment) {
        return Result.success(topicQuestionCommentService.createCommentForCurrentUser(id, comment));
    }

    /** 删除问题评论 */
    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteQuestionComment(@PathVariable Long commentId) {
        topicQuestionCommentService.deleteComment(commentId);
        return Result.success();
    }

    /** 获取评论的回复列表 */
    @GetMapping("/comments/{commentId}/replies")
    public Result<List<TopicQuestionComment>> getCommentReplies(@PathVariable Long commentId) {
        return Result.success(topicQuestionCommentService.getRepliesByParentId(commentId));
    }

    /** 评论点赞 */
    @PostMapping("/comments/{commentId}/like/{stuId}")
    public Result<Boolean> likeComment(@PathVariable Long commentId, @PathVariable Long stuId) {
        topicQuestionCommentService.likeComment(commentId, stuId);
        return Result.success(true);
    }

    /** 取消评论点赞 */
    @DeleteMapping("/comments/{commentId}/like/{stuId}")
    public Result<Boolean> unlikeComment(@PathVariable Long commentId, @PathVariable Long stuId) {
        topicQuestionCommentService.unlikeComment(commentId, stuId);
        return Result.success(true);
    }

    /** 评论点赞状态 */
    @GetMapping("/comments/{commentId}/like/status/{stuId}")
    public Result<Boolean> getCommentLikeStatus(@PathVariable Long commentId,
                                                @PathVariable Long stuId) {
        return Result.success(topicQuestionCommentService.isCommentLiked(commentId, stuId));
    }

    /** 获取问题图片列表 */
    @GetMapping("/{id}/images")
    public Result<List<String>> getQuestionImages(@PathVariable Long id) {
        return Result.success(topicQuestionService.getQuestionImages(id));
    }

    /** 为问题追加图片 */
    @PostMapping("/{id}/images")
    public Result<List<String>> addQuestionImages(@PathVariable Long id,
                                                  @RequestBody QuestionImagesDTO dto) {
        return Result.success(topicQuestionService.addQuestionImagesForCurrentUser(id, dto));
    }

    /** 删除问题图片 */
    @DeleteMapping("/images/{imageId}")
    public Result<Boolean> deleteQuestionImage(@PathVariable Long imageId) {
        topicQuestionService.deleteQuestionImage(imageId);
        return Result.success(true);
    }

    /** 采纳问题 */
    @PutMapping("/{id}/adopt")
    public Result<Void> adoptQuestion(@PathVariable Long id) {
        topicQuestionService.adoptQuestion(id);
        return Result.success();
    }

    /** 取消采纳问题 */
    @PutMapping("/{id}/cancel-adopt")
    public Result<Void> cancelAdoptQuestion(@PathVariable Long id) {
        topicQuestionService.cancelAdoptQuestion(id);
        return Result.success();
    }

    /** 批量采纳问题 */
    @PutMapping("/batch-adopt")
    public Result<Void> batchAdoptQuestions(@RequestBody BatchAdoptDTO dto) {
        topicQuestionService.batchAdoptQuestions(dto.getIds());
        return Result.success();
    }

    /** 不采纳问题 */
    @PutMapping("/{id}/reject")
    public Result<Void> rejectQuestion(@PathVariable Long id) {
        topicQuestionService.rejectQuestion(id);
        return Result.success();
    }
}
