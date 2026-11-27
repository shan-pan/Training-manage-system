package com.company.training.modules.community.mapper;

import com.company.training.modules.community.entity.TopicQuestionLike;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TopicQuestionLikeMapper {
    // 根据主键删除点赞记录
    int deleteByPrimaryKey(Long id);
    // 插入点赞记录
    int insert(TopicQuestionLike record);
    // 根据主键查询点赞记录
    TopicQuestionLike selectByPrimaryKey(Long id);
    // 更新点赞记录
    int updateByPrimaryKey(TopicQuestionLike record);
    // 根据学生ID和问题ID查询点赞记录
    TopicQuestionLike selectByStuIdAndQId(@Param("stuId") Long stuId, @Param("qId") Long qId);
    // 根据学生ID查询所有点赞记录
    List<TopicQuestionLike> selectByStudentId(Long stuId);
    // 根据问题ID查询所有点赞记录
    List<TopicQuestionLike> selectByQuestionId(Long qId);
}