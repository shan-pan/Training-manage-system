package com.company.training.modules.learning.mapper;

import com.company.training.modules.learning.dto.StudentCheckDateDTO;
import com.company.training.modules.learning.entity.StudentClock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface StudentClockMapper {

    StudentClock selectTodayByStuId(@Param("stuId") Long stuId);

    int insert(StudentClock record);

    /** 幂等落库：同一天重复插入返回 0 */
    int insertIgnore(@Param("stuId") Long stuId,
                     @Param("checkDate") LocalDate checkDate,
                     @Param("time") Integer time,
                     @Param("createTime") LocalDateTime createTime);

    List<LocalDate> selectDatesBetween(@Param("stuId") Long stuId,
                                       @Param("from") LocalDate from,
                                       @Param("to") LocalDate to);

    /** 运维重建 Redis Bitmap 用：某月所有学生的打卡日期 */
    List<StudentCheckDateDTO> selectAllDatesBetween(@Param("from") LocalDate from,
                                                    @Param("to") LocalDate to);
}
