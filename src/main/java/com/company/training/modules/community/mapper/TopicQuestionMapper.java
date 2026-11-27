package com.company.training.modules.community.mapper;

import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.vo.TopicQuestionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TopicQuestionMapper {
    // 根据主键删除问题
    int deleteByPrimaryKey(Long id);
    // 插入问题
    int insert(TopicQuestion record);

    // 根据主键查询问题
    TopicQuestion selectByPrimaryKey(Long id);
    // 更新问题
    int updateByPrimaryKey(TopicQuestion record);
    // 查询所有问题
    List<TopicQuestion> selectAll();
    // 查询所有问题VO
    List<TopicQuestionVO> selectAllVO();
    // 分页查询问题
    List<TopicQuestion> selectWithPagination(@Param("offset") int offset, @Param("pageSize") int pageSize);
    // 根据学生ID查询所有问题
    List<TopicQuestion> selectByStudentId(Long stuId);
    // 根据班级ID查询所有问题
    List<TopicQuestion> selectByClassId(Long classId);
    // 增加点赞数
    int incrementLikeNum(Long id);
    // 减少点赞数
    int decrementLikeNum(Long id);
    // 增加收藏数
    int incrementCollectionNum(Long id);
    // 减少收藏数
    int decrementCollectionNum(Long id);
    // 查询所有问题类型
    List<String> selectDistinctQuestionTypes();
    // 根据问题ID查询所有图片URL
    List<String> selectImagesByQuestionId(@Param("qId") Long qId);
    // 插入图片URL
    int insertImage(@Param("qId") Long qId, @Param("url") String url);
    // 逻辑删除图片URL
    int logicalDeleteImage(@Param("imageId") Long imageId);
    // 根据图片ID查询问题ID
    Long selectQuestionIdByImageId(@Param("imageId") Long imageId);

    String selectImageUrlById(@Param("imageId") Long imageId);
}