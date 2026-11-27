package com.company.training.modules.teacher.mapper;

import com.company.training.modules.teacher.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TeacherMapper {
    Teacher selectByPrimaryKey(Long id);
    List<Teacher> selectAll();

    int insert(Teacher teacher);
    int logicalDeleteByPrimaryKey(@Param("id") Long id);

    Teacher selectByUserId(@Param("userId") Long userId);
    int updateByPrimaryKey(Teacher teacher);

    Teacher selectTeacherWithAvatar(@Param("id") Long id);
}