package com.company.training.modules.student.service;

import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import com.github.pagehelper.PageInfo;
import java.util.List;

public interface StudentService {
    List<StudentVO> getAllActiveStudents();
    PageInfo<StudentVO> getStudentList(StudentQueryVO queryVO);
    boolean saveStudent(Student student);
    boolean updateStudent(Student student);
    boolean deleteStudent(Long id);
    StudentVO getStudentById(Long id);
    // 根据用户 ID 获取学生信息
    Student getStudentByUserId(Long userId);

    // 学生个人中心
    StudentVO getStudentProfile(Long userId);
    StudentVO updateStudentProfile(Long userId, StudentProfileDTO profileDTO);

    // -------------------- Controller 用例 --------------------

    /** 当前用户可见的学生列表（学生仅返回展示字段） */
    List<StudentVO> getAllActiveStudentsForCurrentUser();

    /** 教师查看学生详情 */
    StudentVO getStudentByIdForCurrentUser(Long id);

    /** 当前学生个人资料 */
    StudentVO getStudentProfileForCurrentUser();

    /** 当前学生更新个人资料 */
    StudentVO updateStudentProfileForCurrentStudent(StudentProfileDTO profileDTO);
    
    // 签到相关方法
    CheckinResultDTO performCheckin(Long stuId);
    boolean canCheckinToday(Long stuId);
    void addPoints(Long stuId, Long points);
    
    // 班级相关方法
    List<TrainingClass> getClassesByStudentId(Long studentId);
    List<ClassCourseVO> getClassCoursesByStudentId(Long studentId);

    // 新增学生信息（同时创建 role=1 的用户账号）
    Student saveStudentWithUser(StudentUserDTO studentUserDTO);
}