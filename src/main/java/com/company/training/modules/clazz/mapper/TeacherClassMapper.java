package com.company.training.modules.clazz.mapper;

import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.clazz.entity.TrainingClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeacherClassMapper {

    List<Teacher> selectTeachersByClassId(@Param("classId") Long classId);

    List<TrainingClass> selectClassesByTeacherId(@Param("teacherId") Long teacherId);

    /** 添加关联；已存在（含逻辑删除）时恢复为未删除 */
    int upsert(@Param("classId") Long classId, @Param("teacherId") Long teacherId);

    int logicalDelete(@Param("classId") Long classId, @Param("teacherId") Long teacherId);
}
