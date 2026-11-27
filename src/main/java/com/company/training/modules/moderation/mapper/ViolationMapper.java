package com.company.training.modules.moderation.mapper;

import com.company.training.modules.moderation.entity.ContextViolation;
import com.company.training.modules.moderation.entity.ImageViolation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ViolationMapper {

    List<ContextViolation> selectContextPage(@Param("role") Integer role,
                                             @Param("conclusionType") Integer conclusionType);

    List<ImageViolation> selectImagePage(@Param("role") Integer role,
                                         @Param("conclusionType") Integer conclusionType);

    ContextViolation selectContextById(@Param("id") Long id);

    ImageViolation selectImageById(@Param("id") Long id);

    int logicalDeleteContext(@Param("id") Long id);

    int logicalDeleteImage(@Param("id") Long id);

    int insertUserViolation(@Param("uid") Long uid);

    Map<String, Object> summary();
}
