package com.company.training.modules.clazz.mapper;

import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.clazz.entity.StudentClass;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StudentClassMapper {
    int insert(StudentClass record);
    int deleteByPrimaryKey(Long id);
    StudentClass selectByPrimaryKey(Long id);
    List<StudentClass> selectAll();
    int updateByPrimaryKey(StudentClass record);
    
    // 根据班级ID查找学生
    List<StudentClass> findByClassId(@Param("classId") Long classId);
    
    // 根据班级ID查找学生详细信息（含账号/头像）
    List<StudentVO> findStudentsByClassId(@Param("classId") Long classId);
    
    // 删除学生班级关联
    int deleteByStudentIdAndClassId(@Param("stuId") Long stuId, @Param("classId") Long classId);
    
    // 删除学生班级关联
    int delete(@Param("classId") Long classId, @Param("studentId") Long studentId);
    
    // 根据学生ID查找班级列表
    List<TrainingClass> findClassesByStudentId(@Param("studentId") Long studentId);
    
    // 根据学生ID查找班级课程列表
    List<ClassCourseVO> findClassCoursesByStudentId(@Param("studentId") Long studentId);

    // 学生是否通过班级获得该课程
    int countCourseForStudent(@Param("stuId") Long stuId, @Param("couId") Long couId);

    void deleteByClassId(Long id);

    // 批量加入班级（INSERT IGNORE，已存在的不重复插入）
    int batchInsert(@Param("classId") Long classId, @Param("stuIds") List<Long> stuIds);
}