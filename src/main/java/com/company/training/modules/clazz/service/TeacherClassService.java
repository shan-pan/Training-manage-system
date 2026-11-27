package com.company.training.modules.clazz.service;

import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.teacher.entity.Teacher;
import java.util.List;

public interface TeacherClassService{
    List<Teacher> getTeachersByClassId(Long classId);
    List<TrainingClass> getClassesByTeacherId(Long teacherId);
    boolean addTeacherToClass(Long classId, Long teacherId);
    boolean removeTeacherFromClass(Long classId, Long teacherId);

}
