package com.company.training.modules.course.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.course.entity.CourseType;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseTypeMapper;
import com.company.training.modules.course.service.CourseTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class CourseTypeServiceImpl implements CourseTypeService {

    @Autowired
    private CourseTypeMapper courseTypeMapper;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public List<CourseType> getCourseTypeTree() {
        // 获取所有父类型 (parent_type_id = 0)
        List<CourseType> parentTypes = courseTypeMapper.selectByParentId(0L);

        // 为每个父类型设置子类型，并补充课程数
        parentTypes.forEach(parent -> {
            List<CourseType> children = courseTypeMapper.selectByParentId(parent.getId());
            parent.setChildren(children);
            fillCourseCount(parent);
            children.forEach(this::fillCourseCount);
        });

        return parentTypes;
    }

    private void fillCourseCount(CourseType type) {
        type.setCourseCount(courseTypeMapper.countCourses(type.getId()));
    }

    @Override
    public List<CourseType> getChildrenByParentId(Long parentId) {
        return courseTypeMapper.selectByParentId(parentId);
    }

    @Override
    public CourseType getTypeById(Long id) {
        return courseTypeMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional
    public CourseType createType(CourseType courseType) {
        authUtil.requireTeacher();
        validateName(courseType.getTypeName());
        Long parentId = courseType.getParentTypeId() != null ? courseType.getParentTypeId() : 0L;
        validateParent(parentId, null);
        courseType.setParentTypeId(parentId);
        if (courseTypeMapper.insert(courseType) <= 0 || courseType.getId() == null) {
            throw new BusinessException("新增课程分类失败");
        }
        log.info("新增课程分类: id={}, name={}, parentId={}",
                courseType.getId(), courseType.getTypeName(), courseType.getParentTypeId());
        return courseTypeMapper.selectByPrimaryKey(courseType.getId());
    }

    @Override
    @Transactional
    public boolean updateType(Long id, CourseType courseType) {
        authUtil.requireTeacher();
        CourseType existing = courseTypeMapper.selectByPrimaryKey(id);
        if (existing == null) {
            throw new BusinessException(404, "课程分类不存在");
        }
        validateName(courseType.getTypeName());
        Long parentId = courseType.getParentTypeId() != null ? courseType.getParentTypeId() : 0L;
        validateParent(parentId, id);

        existing.setTypeName(courseType.getTypeName());
        existing.setParentTypeId(parentId);
        boolean success = courseTypeMapper.updateByPrimaryKey(existing) > 0;
        log.info("更新课程分类: id={}, name={}, parentId={}", id, courseType.getTypeName(), parentId);
        return success;
    }

    @Override
    @Transactional
    public boolean deleteType(Long id) {
        authUtil.requireTeacher();
        CourseType existing = courseTypeMapper.selectByPrimaryKey(id);
        if (existing == null) {
            throw new BusinessException(404, "课程分类不存在");
        }
        if (courseTypeMapper.countChildren(id) > 0) {
            throw new BusinessException("该分类下仍有子分类，无法删除");
        }
        if (courseTypeMapper.countCourses(id) > 0) {
            throw new BusinessException("仍有课程使用该分类，无法删除");
        }
        boolean success = courseTypeMapper.logicalDeleteByPrimaryKey(id) > 0;
        log.info("删除课程分类: id={}, success={}", id, success);
        return success;
    }

    private void validateName(String typeName) {
        if (typeName == null || typeName.isBlank()) {
            throw new BusinessException("分类名称不能为空");
        }
        if (typeName.length() > 50) {
            throw new BusinessException("分类名称不能超过50个字符");
        }
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (currentId != null && parentId.equals(currentId)) {
            throw new BusinessException("父分类不能是自身");
        }
        CourseType parent = courseTypeMapper.selectByPrimaryKey(parentId);
        if (parent == null) {
            throw new BusinessException("父分类不存在");
        }
        // 防止把分类挂到自己的子孙节点下形成环
        Long cursor = parentId;
        int guard = 0;
        while (cursor != null && cursor != 0L && guard++ < 100) {
            if (currentId != null && cursor.equals(currentId)) {
                throw new BusinessException("不能把分类移动到自己的子分类下");
            }
            CourseType node = courseTypeMapper.selectByPrimaryKey(cursor);
            if (node == null) {
                break;
            }
            cursor = node.getParentTypeId();
        }
    }
}
