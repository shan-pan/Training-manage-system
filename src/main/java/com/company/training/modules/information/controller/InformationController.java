package com.company.training.modules.information.controller;
import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.information.entity.Information;
import com.company.training.modules.information.entity.InformationCollection;
import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.vo.InformationVO;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.information.service.InformationService;
import com.company.training.modules.information.dto.InformationCommentsDTO;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供资讯接口（列表、详情、评论、点赞、收藏）
 */
@Slf4j
@RestController
@RequestMapping("/api/information")
public class InformationController {
    
    @Autowired
    private InformationService informationService;

    @Autowired
    private AuthUtil authUtil;
    
    // 获取所有资讯
    @GetMapping("/list")
    public Result<PageInfo<InformationVO>> getAllInformation(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(informationService.getInformationPage(pageNum, pageSize, keyword));
    }
    
    // 根据ID获取资讯详情
    @GetMapping("/{id}")
    public Result<Information> getInformationById(@PathVariable Long id) {
        try {
            Information information = informationService.getInformationById(id);
            if (information != null) {
                return Result.success(information);
            } else {
                return Result.error("资讯不存在");
            }
        } catch (Exception e) {
            log.warn("获取资讯详情失败: {}", e.getMessage(), e);
            return Result.error("获取资讯详情失败: " + e.getMessage());
        }
    }
    
    // 根据教师ID获取资讯
    @GetMapping("/teacher/{teaId}")
    public Result<List<Information>> getInformationByTeacherId(@PathVariable Long teaId) {
        try {
            List<Information> informationList = informationService.getInformationByTeacherId(teaId);
            return Result.success(informationList);
        } catch (Exception e) {
            log.warn("获取教师资讯失败: {}", e.getMessage(), e);
            return Result.error("获取教师资讯失败: " + e.getMessage());
        }
    }
    
    // 创建资讯
    @PostMapping
    public Result<Information> createInformation(@RequestBody Information information,
                                                 HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Long teacherId = authUtil.currentTeacherId(request);
        if (information.getTeaId() == null) {
            information.setTeaId(teacherId);
        } else if (!teacherId.equals(information.getTeaId())) {
            throw new BusinessException(403, "只能发布自己的资讯");
        }
        try {
            Information createdInfo = informationService.createInformation(information);
            return Result.success(createdInfo);
        } catch (Exception e) {
            log.warn("创建资讯失败: {}", e.getMessage(), e);
            return Result.error("创建资讯失败: " + e.getMessage());
        }
    }

    // 更新资讯
    @PutMapping("/{id}")
    public Result<Information> updateInformation(@PathVariable Long id, @RequestBody Information information,
                                                 HttpServletRequest request) {
        authUtil.requireTeacher(request);
        requireOwnInformation(request, id);
        try {
            information.setId(id);
            Information updatedInfo = informationService.updateInformation(information);
            return Result.success(updatedInfo);
        } catch (Exception e) {
            log.warn("更新资讯失败: {}", e.getMessage(), e);
            return Result.error("更新资讯失败: " + e.getMessage());
        }
    }

    // 删除资讯
    @DeleteMapping("/{id}")
    public Result<String> deleteInformation(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        requireOwnInformation(request, id);
        try {
            boolean success = informationService.deleteInformation(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.warn("删除资讯失败: {}", e.getMessage(), e);
            return Result.error("删除资讯失败: " + e.getMessage());
        }
    }

    private void requireOwnInformation(HttpServletRequest request, Long id) {
        Information information = informationService.getInformationById(id);
        if (information == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        Long teacherId = authUtil.currentTeacherId(request);
        if (information.getTeaId() == null || !teacherId.equals(information.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的资讯");
        }
    }
    
    // 点赞资讯
    @PostMapping("/{infoId}/like/{stuId}")
    public Result<String> likeInformation(@PathVariable Long infoId, @PathVariable Long stuId,
                                          HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.likeInformation(stuId, infoId);
            if (success) {
                return Result.success("点赞成功");
            } else {
                return Result.error("已经点赞过了");
            }
        } catch (Exception e) {
            log.warn("点赞失败: {}", e.getMessage(), e);
            return Result.error("点赞失败: " + e.getMessage());
        }
    }
    
    // 取消点赞资讯
    @DeleteMapping("/{infoId}/like/{stuId}")
    public Result<String> unlikeInformation(@PathVariable Long infoId, @PathVariable Long stuId,
                                            HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.unlikeInformation(stuId, infoId);
            if (success) {
                return Result.success("取消点赞成功");
            } else {
                return Result.error("取消点赞失败");
            }
        } catch (Exception e) {
            log.warn("取消点赞失败: {}", e.getMessage(), e);
            return Result.error("取消点赞失败: " + e.getMessage());
        }
    }
    
    // 收藏资讯
    @PostMapping("/{infoId}/collect/{stuId}")
    public Result<String> collectInformation(@PathVariable Long infoId, @PathVariable Long stuId,
                                             HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.collectInformation(stuId, infoId);
            if (success) {
                return Result.success("收藏成功");
            } else {
                return Result.error("已经收藏过了");
            }
        } catch (Exception e) {
            log.warn("收藏失败: {}", e.getMessage(), e);
            return Result.error("收藏失败: " + e.getMessage());
        }
    }
    
    // 取消收藏资讯
    @DeleteMapping("/{infoId}/collect/{stuId}")
    public Result<String> uncollectInformation(@PathVariable Long infoId, @PathVariable Long stuId,
                                               HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.uncollectInformation(stuId, infoId);
            if (success) {
                return Result.success("取消收藏成功");
            } else {
                return Result.error("取消收藏失败");
            }
        } catch (Exception e) {
            log.warn("取消收藏失败: {}", e.getMessage(), e);
            return Result.error("取消收藏失败: " + e.getMessage());
        }
    }
    
    // 获取学生收藏的资讯
    @GetMapping("/collections/{stuId}")
    public Result<List<InformationCollection>> getCollectionsByStudentId(@PathVariable Long stuId,
                                                                         HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            List<InformationCollection> collections = informationService.getCollectionsByStudentId(stuId);
            return Result.success(collections);
        } catch (Exception e) {
            log.warn("获取收藏列表失败: {}", e.getMessage(), e);
            return Result.error("获取收藏列表失败: " + e.getMessage());
        }
    }
    
    // 检查用户是否点赞了资讯
    @GetMapping("/{infoId}/like/status/{stuId}")
    public Result<Boolean> checkLikeStatus(@PathVariable Long infoId, @PathVariable Long stuId,
                                           HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean isLiked = informationService.isLiked(stuId, infoId);
            return Result.success(isLiked);
        } catch (Exception e) {
            log.warn("检查点赞状态失败: {}", e.getMessage(), e);
            return Result.error("检查点赞状态失败: " + e.getMessage());
        }
    }
    
    // 检查用户是否收藏了资讯
    @GetMapping("/{infoId}/collect/status/{stuId}")
    public Result<Boolean> checkCollectStatus(@PathVariable Long infoId, @PathVariable Long stuId,
                                              HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean isCollected = informationService.isCollected(stuId, infoId);
            return Result.success(isCollected);
        } catch (Exception e) {
            log.warn("检查收藏状态失败: {}", e.getMessage(), e);
            return Result.error("检查收藏状态失败: " + e.getMessage());
        }
    }
    
    // 检查用户是否点赞了评论
    @GetMapping("/comments/{commentId}/like/status/{stuId}")
    public Result<Boolean> checkCommentLikeStatus(@PathVariable Long commentId, @PathVariable Long stuId,
                                                  HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean isLiked = informationService.isCommentLiked(stuId, commentId);
            return Result.success(isLiked);
        } catch (Exception e) {
            log.warn("检查评论点赞状态失败: {}", e.getMessage(), e);
            return Result.error("检查评论点赞状态失败: " + e.getMessage());
        }
    }
    
    // 获取资讯评论
    @GetMapping("/{id}/comments")
    public Result<List<InformationCommentsDTO>> getCommentsByInfoId(@PathVariable Long id) {
        try {
            List<InformationCommentsDTO> comments = informationService.getCommentsByInfoIdWithUserInfo(id);
            return Result.success(comments);
        } catch (Exception e) {
            log.error("接口处理异常", e);
            return Result.error("获取评论失败");
        }
    }
    
    // 教师端全量评论分页（评论管理页）
    @GetMapping("/comments")
    public Result<PageInfo<InformationCommentsDTO>> getAllComments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(informationService.getCommentPage(pageNum, pageSize, keyword));
    }

    // 获取某条评论的回复列表
    @GetMapping("/comments/{commentId}/replies")
    public Result<List<InformationComments>> getReplies(@PathVariable Long commentId) {
        return Result.success(informationService.getRepliesByParentId(commentId));
    }

    // 创建评论
    @PostMapping("/{infoId}/comments")
    public Result<InformationComments> createComment(@PathVariable Long infoId,
                                                     @RequestBody InformationComments comment,
                                                     HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        comment.setInfoId(infoId);
        comment.setUserId(user.getId());
        try {
            InformationComments createdComment = informationService.createComment(comment);
            return Result.success(createdComment);
        } catch (Exception e) {
            log.warn("创建评论失败: {}", e.getMessage(), e);
            return Result.error("创建评论失败: " + e.getMessage());
        }
    }
    
    // 删除评论
    @DeleteMapping("/comments/{commentId}")
    public Result<String> deleteComment(@PathVariable Long commentId, HttpServletRequest request) {
        InformationComments comment = informationService.getCommentById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        authUtil.requireCommentOwnerOrTeacher(request, comment.getUserId(), null);
        try {
            boolean success = informationService.deleteComment(commentId);
            if (success) {
                return Result.success("删除评论成功");
            } else {
                return Result.error("删除评论失败");
            }
        } catch (Exception e) {
            log.warn("删除评论失败: {}", e.getMessage(), e);
            return Result.error("删除评论失败: " + e.getMessage());
        }
    }
    
    // 点赞评论
    @PostMapping("/comments/{commentId}/like/{stuId}")
    public Result<String> likeComment(@PathVariable Long commentId, @PathVariable Long stuId,
                                      HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.likeComment(stuId, commentId);
            if (success) {
                return Result.success("点赞评论成功");
            } else {
                return Result.error("已经点赞过了");
            }
        } catch (Exception e) {
            log.warn("点赞评论失败: {}", e.getMessage(), e);
            return Result.error("点赞评论失败: " + e.getMessage());
        }
    }
    
    // 取消点赞评论
    @DeleteMapping("/comments/{commentId}/like/{stuId}")
    public Result<String> unlikeComment(@PathVariable Long commentId, @PathVariable Long stuId,
                                        HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        try {
            boolean success = informationService.unlikeComment(stuId, commentId);
            if (success) {
                return Result.success("取消点赞评论成功");
            } else {
                return Result.error("取消点赞评论失败");
            }
        } catch (Exception e) {
            log.warn("取消点赞评论失败: {}", e.getMessage(), e);
            return Result.error("取消点赞评论失败: " + e.getMessage());
        }
    }
}
