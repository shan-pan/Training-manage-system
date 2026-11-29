package com.company.training.modules.information.service.impl;
import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.information.entity.Information;
import com.company.training.modules.information.entity.InformationCollection;
import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.entity.InformationCommentsLike;
import com.company.training.modules.information.entity.InformationLike;
import com.company.training.modules.information.mapper.InformationMapper;
import com.company.training.modules.information.mapper.InformationCollectionMapper;
import com.company.training.modules.information.mapper.InformationCommentsMapper;
import com.company.training.modules.information.mapper.InformationCommentsLikeMapper;
import com.company.training.modules.information.mapper.InformationLikeMapper;
import com.company.training.modules.information.vo.InformationVO;
import com.company.training.modules.information.service.InformationService;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.information.dto.InformationCommentsDTO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class InformationServiceImpl implements InformationService {
    
    @Autowired
    private InformationMapper informationMapper;
    
    @Autowired
    private InformationLikeMapper informationLikeMapper;
    
    @Autowired
    private InformationCollectionMapper informationCollectionMapper;
    
    @Autowired
    private InformationCommentsMapper informationCommentsMapper;
    
    @Autowired
    private InformationCommentsLikeMapper informationCommentsLikeMapper;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private MessageService messageService;

    @Override
    public Information createInformation(Information information) {
        authUtil.requireTeacher();
        Long teacherId = authUtil.currentTeacherId();
        if (information.getTeaId() == null) {
            information.setTeaId(teacherId);
        } else if (!teacherId.equals(information.getTeaId())) {
            throw new BusinessException(403, "只能发布自己的资讯");
        }
        information.setCreateTime(new Date());
        information.setUpdateTime(new Date());
        information.setDeleted(0);
        information.setInfoLike(0L);
        information.setInfoCollection(0L);
        information.setInfoComment(0L);
        informationMapper.insert(information);
        log.info("创建资讯: id={}, title={}, teacherId={}",
                information.getId(), information.getInfoTitle(), information.getTeaId());
        return information;
    }
    
    @Override
    public Information getInformationById(Long id) {
        Information information = informationMapper.selectByPrimaryKey(id);
        if (information == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        return information;
    }
    
    @Override
    public List<Information> getAllInformation() {
        List<Information> informationList = informationMapper.selectAll();
        // 确保评论数是最新的
        for (Information info : informationList) {
            Long commentCount = (long) informationCommentsMapper.countByInfoId(info.getId());
            if (!commentCount.equals(info.getInfoComment())) {
                // 如果数据库中的评论数与实际不符，更新它
                informationMapper.updateCommentCount(info.getId(), commentCount);
                info.setInfoComment(commentCount);
            }
        }
        return informationList;
    }
    
    @Override
    public PageInfo<InformationVO> getInformationPage(Integer pageNum, Integer pageSize, String keyword) {
        int page = pageNum != null && pageNum > 0 ? pageNum : 1;
        int size = pageSize != null && pageSize > 0 ? pageSize : 10;
        PageHelper.startPage(page, size);
        List<InformationVO> list = informationMapper.selectAllVO(keyword);
        for (InformationVO info : list) {
            Long commentCount = (long) informationCommentsMapper.countByInfoId(info.getId());
            if (!commentCount.equals(info.getInfoComment())) {
                informationMapper.updateCommentCount(info.getId(), commentCount);
                info.setInfoComment(commentCount);
            }
        }
        return new PageInfo<>(list);
    }

    @Override
    public List<Information> getInformationByTeacherId(Long teaId) {
        return informationMapper.selectByTeacherId(teaId);
    }
    
    @Override
    public Information updateInformation(Information information) {
        authUtil.requireTeacher();
        requireOwnInformation(information.getId());
        information.setUpdateTime(new Date());
        
        // 确保统计字段不为 null，如果为 null 则设置为 0
        if (information.getInfoLike() == null) {
            information.setInfoLike(0L);
        }
        if (information.getInfoCollection() == null) {
            information.setInfoCollection(0L);
        }
        if (information.getInfoComment() == null) {
            information.setInfoComment(0L);
        }
        
        informationMapper.updateByPrimaryKey(information);
        log.info("更新资讯: id={}, title={}", information.getId(), information.getInfoTitle());
        return information;
    }

    @Override
    public boolean deleteInformation(Long id) {
        authUtil.requireTeacher();
        requireOwnInformation(id);
        boolean success = informationMapper.deleteByPrimaryKey(id) > 0;
        log.info("删除资讯: id={}, success={}", id, success);
        if (!success) {
            throw new BusinessException("删除失败");
        }
        return true;
    }
    
    @Override
    @Transactional
    public boolean likeInformation(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        // 检查是否已点赞（只查询未删除的记录）
        InformationLike existingLike = informationLikeMapper.selectByStuIdAndInfoId(stuId, infoId);
        if (existingLike != null) {
            throw new BusinessException("已经点赞过了");
        }
        
        // 检查是否存在已删除的记录
        InformationLike deletedLike = informationLikeMapper.selectByStuIdAndInfoIdIncludeDeleted(stuId, infoId);
        if (deletedLike != null && deletedLike.getDeleted() == 1) {
            // 恢复已删除的记录
            deletedLike.setDeleted(0);
            deletedLike.setUpdateTime(new Date());
            informationLikeMapper.updateByPrimaryKey(deletedLike);
        } else {
            // 创建新的点赞记录
            InformationLike like = new InformationLike();
            like.setStuId(stuId);
            like.setInfoId(infoId);
            like.setCreateTime(new Date());
            like.setUpdateTime(new Date());
            like.setDeleted(0);
            informationLikeMapper.insert(like);
        }
        
        // 更新资讯点赞数
        Long likeCount = (long) informationLikeMapper.countByInfoId(infoId);
        informationMapper.updateLikeCount(infoId, likeCount);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean unlikeInformation(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        int result = informationLikeMapper.deleteByStuIdAndInfoId(stuId, infoId);
        if (result > 0) {
            // 更新资讯点赞数
            Long likeCount = (long) informationLikeMapper.countByInfoId(infoId);
            informationMapper.updateLikeCount(infoId, likeCount);
            return true;
        }
        throw new BusinessException("取消点赞失败");
    }
    
    @Override
    public boolean isLiked(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        return informationLikeMapper.selectByStuIdAndInfoId(stuId, infoId) != null;
    }
    
    @Override
    @Transactional
    public boolean collectInformation(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        // 检查是否已收藏（只查询未删除的记录）
        InformationCollection existingCollection = informationCollectionMapper.selectByStuIdAndInfoId(stuId, infoId);
        if (existingCollection != null) {
            throw new BusinessException("已经收藏过了");
        }
        
        // 检查是否存在已删除的记录
        InformationCollection deletedCollection = informationCollectionMapper.selectByStuIdAndInfoIdIncludeDeleted(stuId, infoId);
        if (deletedCollection != null && deletedCollection.getDeleted() == 1) {
            // 恢复已删除的记录
            deletedCollection.setDeleted(0);
            deletedCollection.setUpdateTime(new Date());
            informationCollectionMapper.updateByPrimaryKey(deletedCollection);
        } else {
            // 创建新的收藏记录
            InformationCollection collection = new InformationCollection();
            collection.setStuId(stuId);
            collection.setInfoId(infoId);
            collection.setCreateTime(new Date());
            collection.setUpdateTime(new Date());
            collection.setDeleted(0);
            informationCollectionMapper.insert(collection);
        }
        
        // 更新资讯收藏数
        Long collectionCount = (long) informationCollectionMapper.countByInfoId(infoId);
        informationMapper.updateCollectionCount(infoId, collectionCount);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean uncollectInformation(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        int result = informationCollectionMapper.deleteByStuIdAndInfoId(stuId, infoId);
        if (result > 0) {
            // 更新资讯收藏数
            Long collectionCount = (long) informationCollectionMapper.countByInfoId(infoId);
            informationMapper.updateCollectionCount(infoId, collectionCount);
            return true;
        }
        throw new BusinessException("取消收藏失败");
    }
    
    @Override
    public boolean isCollected(Long stuId, Long infoId) {
        authUtil.requireSelfOrTeacher(stuId);
        return informationCollectionMapper.selectByStuIdAndInfoId(stuId, infoId) != null;
    }
    
    @Override
    public List<InformationCollection> getCollectionsByStudentId(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return informationCollectionMapper.selectByStudentId(stuId);
    }
    
    @Override
    public InformationComments getCommentById(Long id) {
        return informationCommentsMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional
    public InformationComments createComment(InformationComments comment) {
        comment.setCreateTime(new Date());
        comment.setDeleted(0);
        comment.setInfoLikeNum(0L);
        // 设置默认值以避免 NOT NULL 约束错误
        if (comment.getAtId() == null) {
            comment.setAtId(0L); // 0表示未@任何人
        }
        if (comment.getParentCommentsId() == null) {
            comment.setParentCommentsId(0L); // 0表示一级评论
        }
        
        informationCommentsMapper.insert(comment);
        log.info("创建资讯评论: commentId={}, infoId={}, userId={}",
                comment.getId(), comment.getInfoId(), comment.getUserId());

        // 更新资讯评论数
        Long commentCount = (long) informationCommentsMapper.countByInfoId(comment.getInfoId());
        informationMapper.updateCommentCount(comment.getInfoId(), commentCount);

        // 回复评论时通知父评论作者
        if (comment.getParentCommentsId() != null && comment.getParentCommentsId() > 0) {
            InformationComments parent = informationCommentsMapper.selectByPrimaryKey(comment.getParentCommentsId());
            if (parent != null && parent.getUserId() != null
                    && !parent.getUserId().equals(comment.getUserId())) {
                messageService.sendToUser(parent.getUserId(), 1, comment.getInfoId(),
                        "你的评论收到新回复");
            }
        }

        return comment;
    }
    
    @Override
    public List<InformationComments> getCommentsByInfoId(Long infoId) {
        return informationCommentsMapper.selectByInfoId(infoId);
    }
    
    @Override
    public List<InformationCommentsDTO> getCommentsByInfoIdWithUserInfo(Long infoId) {
        return informationCommentsMapper.selectByInfoIdWithUserInfo(infoId);
    }

    @Override
    public InformationComments createCommentForCurrentUser(Long infoId, InformationComments comment) {
        comment.setInfoId(infoId);
        comment.setUserId(authUtil.currentUser().getId());
        return createComment(comment);
    }

    @Override
    public PageInfo<InformationCommentsDTO> getCommentPage(Integer pageNum, Integer pageSize, String keyword) {
        authUtil.requireTeacher();
        int page = pageNum != null && pageNum > 0 ? pageNum : 1;
        int size = pageSize != null && pageSize > 0 ? pageSize : 10;
        PageHelper.startPage(page, size);
        return new PageInfo<>(informationCommentsMapper.selectAllWithUserInfo(keyword));
    }
    
    @Override
    public List<InformationComments> getRepliesByParentId(Long parentId) {
        return informationCommentsMapper.selectByParentId(parentId);
    }
    
    @Override
    @Transactional
    public boolean deleteComment(Long commentId) {
        InformationComments comment = informationCommentsMapper.selectByPrimaryKey(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        authUtil.requireCommentOwnerOrTeacher(comment.getUserId(), null);
        {
            int result = informationCommentsMapper.deleteByPrimaryKey(commentId);
            if (result > 0) {
                // 更新资讯评论数
                Long commentCount = (long) informationCommentsMapper.countByInfoId(comment.getInfoId());
                informationMapper.updateCommentCount(comment.getInfoId(), commentCount);
                log.info("删除资讯评论: commentId={}, infoId={}", commentId, comment.getInfoId());
                return true;
            }
        }
        throw new BusinessException("删除评论失败");
    }
    
    @Override
    @Transactional
    public boolean likeComment(Long stuId, Long commentId) {
        authUtil.requireSelfOrTeacher(stuId);
        // 检查是否已点赞
        InformationCommentsLike existingLike = informationCommentsLikeMapper.selectByStuIdAndCommentId(stuId, commentId);
        if (existingLike != null) {
            throw new BusinessException("已经点赞过了");
        }
        
        // 创建点赞记录
        InformationCommentsLike like = new InformationCommentsLike();
        like.setStuId(stuId);
        like.setInfoComId(commentId);
        like.setCreateTime(new Date());
        like.setUpdateTime(new Date());
        like.setDeleted(0);
        informationCommentsLikeMapper.insert(like);
        
        // 更新评论点赞数
        Long likeCount = (long) informationCommentsLikeMapper.countByCommentId(commentId);
        informationCommentsMapper.updateLikeCount(commentId, likeCount);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean unlikeComment(Long stuId, Long commentId) {
        authUtil.requireSelfOrTeacher(stuId);
        int result = informationCommentsLikeMapper.deleteByStuIdAndCommentId(stuId, commentId);
        if (result > 0) {
            // 更新评论点赞数
            Long likeCount = (long) informationCommentsLikeMapper.countByCommentId(commentId);
            informationCommentsMapper.updateLikeCount(commentId, likeCount);
            return true;
        }
        throw new BusinessException("取消点赞失败");
    }
    
    @Override
    public boolean isCommentLiked(Long stuId, Long commentId) {
        authUtil.requireSelfOrTeacher(stuId);
        return informationCommentsLikeMapper.selectByStuIdAndCommentId(stuId, commentId) != null;
    }

    private void requireOwnInformation(Long id) {
        Information information = informationMapper.selectByPrimaryKey(id);
        if (information == null) {
            throw new BusinessException(404, "资讯不存在");
        }
        Long teacherId = authUtil.currentTeacherId();
        if (information.getTeaId() == null || !teacherId.equals(information.getTeaId())) {
            throw new BusinessException(403, "只能操作自己的资讯");
        }
    }
}
