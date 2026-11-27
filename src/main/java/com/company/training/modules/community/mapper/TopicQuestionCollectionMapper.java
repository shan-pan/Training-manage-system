package com.company.training.modules.community.mapper;

import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.entity.TopicQuestionCollection;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TopicQuestionCollectionMapper {
    int deleteByPrimaryKey(Long id);
    
    int insert(TopicQuestionCollection record);
    
    TopicQuestionCollection selectByPrimaryKey(Long id);
    
    int updateByPrimaryKey(TopicQuestionCollection record);
    
    TopicQuestionCollection selectByStuIdAndQId(@Param("stuId") Long stuId, @Param("qId") Long qId);
    
    List<TopicQuestionCollection> selectByStudentId(Long stuId);
    
    List<TopicQuestionCollection> selectByQuestionId(Long qId);

    /** 我收藏的问题列表 */
    List<TopicQuestion> selectCollectedQuestions(@Param("stuId") Long stuId);
}