package com.company.training.modules.clazz.service;

import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassQueryVO;
import com.github.pagehelper.PageInfo;
import com.company.training.modules.course.vo.CourseVO;
import java.util.List;

public interface TrainingClassService {
    // Class Info Management
    boolean saveClass(TrainingClass trainingClass);
    boolean updateClass(TrainingClass trainingClass);
    boolean deleteClass(Long id); // Logical delete
    TrainingClass getClassById(Long id);
    TrainingClass getClassByIdForCurrentUser(Long id);
    PageInfo<TrainingClass> getClassList(ClassQueryVO queryVO);
    List<TrainingClass> getAllClasses();


    // Class Student Management
    List<StudentVO> getStudentsByClassId(Long classId);
    List<StudentVO> getAvailableStudentsForClass(Long classId); // Students not in this class
    boolean addStudentToClass(Long classId, Long studentId);
    boolean removeStudentFromClass(Long classId, Long studentId);
    int addStudentsToClass(Long classId, List<Long> stuIds);

    // Class Course Management
    List<CourseVO> getCoursesByClassId(Long classId); // <--- 修改返回类型
    List<CourseVO> getAvailableCoursesForClass(Long classId); // <--- 修改返回类型
    boolean addCourseToClass(Long classId, Long courseId);
    boolean removeCourseFromClass(Long classId, Long courseId);
}