package com.company.training.modules.learning.mapper;

import com.company.training.modules.learning.entity.TodaySituation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TodaySituationMapper {

    /** 按天累加积分；today_situation 有 uk_stu_time，天然 upsert */
    int addDaily(@Param("stuId") Long stuId,
                 @Param("time") long time,
                 @Param("points") long points);

    List<TodaySituation> selectRange(@Param("stuId") Long stuId,
                                     @Param("from") long from,
                                     @Param("to") long to);
}
