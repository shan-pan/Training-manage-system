package com.company.training.modules.information.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.information.dto.InformationCommentsDTO;
import com.company.training.modules.information.entity.Information;
import com.company.training.modules.information.entity.InformationCollection;
import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.service.InformationService;
import com.company.training.modules.information.vo.InformationVO;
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
 * 提供资讯接口（列表、详情、评论、点赞、收藏）
 */
@RestController
@RequestMapping("/api/information")
public class InformationController {

    @Autowired
    private InformationService informationService;

    /** 获取所有资讯 */
    @GetMapping("/list")
    public Result<PageInfo<InformationVO>> getAllInformation(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(informationService.getInformationPage(pageNum, pageSize, keyword));
    }

    /** 根据ID获取资讯详情 */
    @GetMapping("/{id}")
    public Result<Information> getInformationById(@PathVariable Long id) {
        return Result.success(informationService.getInformationById(id));
    }

    /** 根据教师ID获取资讯 */
    @GetMapping("/teacher/{teaId}")
    public Result<List<Information>> getInformationByTeacherId(@PathVariable Long teaId) {
        return Result.success(informationService.getInformationByTeacherId(teaId));
    }

    /** 创建资讯 */
    @PostMapping
    public Result<Information> createInformation(@RequestBody Information information) {
        return Result.success(informationService.createInformation(information));
    }

    /** 更新资讯 */
    @PutMapping("/{id}")
    public Result<Information> updateInformation(@PathVariable Long id,
                                                 @RequestBody Information information) {
        information.setId(id);
        return Result.success(informationService.updateInformation(information));
    }

    /** 删除资讯 */
    @DeleteMapping("/{id}")
    public Result<String> deleteInformation(@PathVariable Long id) {
        informationService.deleteInformation(id);
        return Result.success("删除成功");
    }

    /** 点赞资讯 */
    @PostMapping("/{infoId}/like/{stuId}")
    public Result<String> likeInformation(@PathVariable Long infoId, @PathVariable Long stuId) {
        informationService.likeInformation(stuId, infoId);
        return Result.success("点赞成功");
    }

    /** 取消点赞资讯 */
    @DeleteMapping("/{infoId}/like/{stuId}")
    public Result<String> unlikeInformation(@PathVariable Long infoId, @PathVariable Long stuId) {
        informationService.unlikeInformation(stuId, infoId);
        return Result.success("取消点赞成功");
    }

    /** 收藏资讯 */
    @PostMapping("/{infoId}/collect/{stuId}")
    public Result<String> collectInformation(@PathVariable Long infoId, @PathVariable Long stuId) {
        informationService.collectInformation(stuId, infoId);
        return Result.success("收藏成功");
    }

    /** 取消收藏资讯 */
    @DeleteMapping("/{infoId}/collect/{stuId}")
    public Result<String> uncollectInformation(@PathVariable Long infoId, @PathVariable Long stuId) {
        informationService.uncollectInformation(stuId, infoId);
        return Result.success("取消收藏成功");
    }

    /** 获取学生收藏的资讯 */
    @GetMapping("/collections/{stuId}")
    public Result<List<InformationCollection>> getCollectionsByStudentId(@PathVariable Long stuId) {
        return Result.success(informationService.getCollectionsByStudentId(stuId));
    }

    /** 检查用户是否点赞了资讯 */
    @GetMapping("/{infoId}/like/status/{stuId}")
    public Result<Boolean> checkLikeStatus(@PathVariable Long infoId, @PathVariable Long stuId) {
        return Result.success(informationService.isLiked(stuId, infoId));
    }

    /** 检查用户是否收藏了资讯 */
    @GetMapping("/{infoId}/collect/status/{stuId}")
    public Result<Boolean> checkCollectStatus(@PathVariable Long infoId, @PathVariable Long stuId) {
        return Result.success(informationService.isCollected(stuId, infoId));
    }

    /** 检查用户是否点赞了评论 */
    @GetMapping("/comments/{commentId}/like/status/{stuId}")
    public Result<Boolean> checkCommentLikeStatus(@PathVariable Long commentId, @PathVariable Long stuId) {
        return Result.success(informationService.isCommentLiked(stuId, commentId));
    }

    /** 获取资讯评论 */
    @GetMapping("/{id}/comments")
    public Result<List<InformationCommentsDTO>> getCommentsByInfoId(@PathVariable Long id) {
        return Result.success(informationService.getCommentsByInfoIdWithUserInfo(id));
    }

    /** 教师端全量评论分页（评论管理页） */
    @GetMapping("/comments")
    public Result<PageInfo<InformationCommentsDTO>> getAllComments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(informationService.getCommentPage(pageNum, pageSize, keyword));
    }

    /** 获取某条评论的回复列表 */
    @GetMapping("/comments/{commentId}/replies")
    public Result<List<InformationComments>> getReplies(@PathVariable Long commentId) {
        return Result.success(informationService.getRepliesByParentId(commentId));
    }

    /** 创建评论 */
    @PostMapping("/{infoId}/comments")
    public Result<InformationComments> createComment(@PathVariable Long infoId,
                                                     @RequestBody InformationComments comment) {
        return Result.success(informationService.createCommentForCurrentUser(infoId, comment));
    }

    /** 删除评论 */
    @DeleteMapping("/comments/{commentId}")
    public Result<String> deleteComment(@PathVariable Long commentId) {
        informationService.deleteComment(commentId);
        return Result.success("删除评论成功");
    }

    /** 点赞评论 */
    @PostMapping("/comments/{commentId}/like/{stuId}")
    public Result<String> likeComment(@PathVariable Long commentId, @PathVariable Long stuId) {
        informationService.likeComment(stuId, commentId);
        return Result.success("点赞评论成功");
    }

    /** 取消点赞评论 */
    @DeleteMapping("/comments/{commentId}/like/{stuId}")
    public Result<String> unlikeComment(@PathVariable Long commentId, @PathVariable Long stuId) {
        informationService.unlikeComment(stuId, commentId);
        return Result.success("取消点赞评论成功");
    }
}
