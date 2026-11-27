package com.company.training.modules.student.mapper;

import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface StudentMapper {
    int insert(Student record);
    int updateByPrimaryKey(Student record);
    int logicalDeleteByPrimaryKey(Long id);
    Student selectByPrimaryKey(Long id);
    List<Student> selectAllActiveStudents();
    List<Student> selectByCondition(StudentQueryVO queryVO);
    // 根据用户 ID 查询学生信息
    Student findByUserId(@Param("userId") Long userId);

    // 带 user 账号/头像的查询
    List<StudentVO> selectAllActiveStudentVOs();
    List<StudentVO> selectVOByCondition(StudentQueryVO queryVO);
    StudentVO selectVOByPrimaryKey(@Param("id") Long id);
    StudentVO selectVOByUserId(@Param("userId") Long userId);

    // 学生个人中心只更新允许修改的档案字段
    int updateProfile(Student record);

    // 积分/学习时长原子更新
    int addScore(@Param("stuId") Long stuId, @Param("points") long points);

    int deductScore(@Param("stuId") Long stuId, @Param("points") long points);

    Long selectScore(@Param("stuId") Long stuId);

    int addStudySeconds(@Param("stuId") Long stuId, @Param("seconds") long seconds);
}