package com.company.training.modules.clazz.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.clazz.service.TeacherClassService;
import com.company.training.modules.clazz.service.TrainingClassService;
import com.company.training.modules.teacher.entity.Teacher;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.clazz.mapper.TeacherClassMapper;
import com.company.training.modules.teacher.mapper.TeacherMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class TeacherClassServiceImpl implements TeacherClassService {

    @Autowired
    private TeacherClassMapper teacherClassMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private TrainingClassService trainingClassService;

    @Autowired
    private AuthUtil authUtil;

    public List<Teacher> getTeachersByClassId(Long classId) {
        authUtil.requireTeacher();
        return teacherClassMapper.selectTeachersByClassId(classId);
    }

    public List<TrainingClass> getClassesByTeacherId(Long teacherId) {
        authUtil.requireSelfTeacher(teacherId);
        return teacherClassMapper.selectClassesByTeacherId(teacherId);
    }

    @Transactional
    public boolean addTeacherToClass(Long classId, Long teacherId) {
        authUtil.requireAdmin();
        if (trainingClassService.getClassById(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (teacherMapper.selectByPrimaryKey(teacherId) == null) {
            throw new BusinessException(404, "教师不存在");
        }
        boolean success = teacherClassMapper.upsert(classId, teacherId) > 0;
        log.info("班级绑定教师: classId={}, teacherId={}, success={}", classId, teacherId, success);
        return success;
    }

    @Transactional
    public boolean removeTeacherFromClass(Long classId, Long teacherId) {
        authUtil.requireAdmin();
        boolean success = teacherClassMapper.logicalDelete(classId, teacherId) > 0;
        log.info("班级解绑教师: classId={}, teacherId={}, success={}", classId, teacherId, success);
        return success;
    }
}
