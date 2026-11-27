package com.company.training.modules.course.mapper;

import com.company.training.modules.course.entity.CourseType;
import java.util.List;

public interface CourseTypeMapper {
    List<CourseType> selectAll();

    List<CourseType> selectByParentId(Long parentId);

    CourseType selectByPrimaryKey(Long id);

    int insert(CourseType record);

    int updateByPrimaryKey(CourseType record);

    int logicalDeleteByPrimaryKey(Long id);

    int countChildren(Long parentId);

    int countCourses(Long typeId);
}