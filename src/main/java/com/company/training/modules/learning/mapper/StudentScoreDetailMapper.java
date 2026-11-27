package com.company.training.modules.learning.mapper;

import com.company.training.modules.learning.entity.StudentScoreDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface StudentScoreDetailMapper {

    int insert(StudentScoreDetail detail);

    List<StudentScoreDetail> selectPageByStuId(@Param("stuId") Long stuId);

    Long sumPointsSince(@Param("stuId") Long stuId, @Param("from") LocalDateTime from);
}
