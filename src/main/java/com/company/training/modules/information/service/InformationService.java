package com.company.training.modules.information.service;

import com.company.training.modules.information.entity.Information;
import com.company.training.modules.information.entity.InformationCollection;
import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.vo.InformationVO;
import com.company.training.modules.information.dto.InformationCommentsDTO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface InformationService {
    // 资讯管理
    Information createInformation(Information information);
    
    Information getInformationById(Long id);
    
    List<Information> getAllInformation();

    PageInfo<InformationVO> getInformationPage(Integer pageNum, Integer pageSize, String keyword);
    
    List<Information> getInformationByTeacherId(Long teaId);
    
    Information updateInformation(Information information);
    
    boolean deleteInformation(Long id);
    
    // 资讯点赞
    boolean likeInformation(Long stuId, Long infoId);
    
    boolean unlikeInformation(Long stuId, Long infoId);
    
    boolean isLiked(Long stuId, Long infoId);
    
    // 资讯收藏
    boolean collectInformation(Long stuId, Long infoId);
    
    boolean uncollectInformation(Long stuId, Long infoId);
    
    boolean isCollected(Long stuId, Long infoId);
    
    List<InformationCollection> getCollectionsByStudentId(Long stuId);
    
    // 资讯评论
    InformationComments createComment(InformationComments comment);

    /** 当前登录用户发表评论 */
    InformationComments createCommentForCurrentUser(Long infoId, InformationComments comment);

    InformationComments getCommentById(Long id);
    
    List<InformationComments> getCommentsByInfoId(Long infoId);
    
    List<InformationCommentsDTO> getCommentsByInfoIdWithUserInfo(Long infoId);

    PageInfo<InformationCommentsDTO> getCommentPage(Integer pageNum, Integer pageSize, String keyword);
    
    List<InformationComments> getRepliesByParentId(Long parentId);
    
    boolean deleteComment(Long commentId);
    
    // 评论点赞
    boolean likeComment(Long stuId, Long commentId);
    
    boolean unlikeComment(Long stuId, Long commentId);
    
    boolean isCommentLiked(Long stuId, Long commentId);
}