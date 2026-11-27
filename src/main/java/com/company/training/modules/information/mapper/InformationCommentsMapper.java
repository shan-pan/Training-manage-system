package com.company.training.modules.information.mapper;

import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.dto.InformationCommentsDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InformationCommentsMapper {
    int deleteByPrimaryKey(Long id);
    
    int insert(InformationComments record);
    
    InformationComments selectByPrimaryKey(Long id);
    
    int updateByPrimaryKey(InformationComments record);
    
    List<InformationComments> selectByInfoId(Long infoId);
    
    List<InformationComments> selectByParentId(Long parentCommentsId);
    
    int updateLikeCount(@Param("id") Long id, @Param("count") Long count);
    
    int countByInfoId(Long infoId);
    
    // 关联查询评论和用户信息
    List<InformationCommentsDTO> selectByInfoIdWithUserInfo(Long infoId);

    List<InformationCommentsDTO> selectAllWithUserInfo(@Param("keyword") String keyword);
}