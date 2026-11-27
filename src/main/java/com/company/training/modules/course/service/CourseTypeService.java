package com.company.training.modules.course.service;

import com.company.training.modules.course.entity.CourseType;
import java.util.List;

public interface CourseTypeService {
    List<CourseType> getCourseTypeTree();
    List<CourseType> getChildrenByParentId(Long parentId);
    CourseType getTypeById(Long id);

    CourseType createType(CourseType courseType);

    boolean updateType(Long id, CourseType courseType);

    boolean deleteType(Long id);
}