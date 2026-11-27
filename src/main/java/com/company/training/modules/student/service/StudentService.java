package com.company.training.modules.student.service;

import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.course.entity.Course;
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
    
    // 购买相关方法
    boolean checkCoursePurchased(Long stuId, Long courseId);
    boolean purchaseCourse(Long stuId, Long courseId, Long coursePrice, String courseName, String teacherName, String coursePic);
    List<StudentOrderDetail> getPurchasedCourses(Long stuId);

    // 订单状态：2 取消（仅待支付）、3 退款（仅已支付）
    StudentOrder updateOrderStatus(Long orderId, Integer status, Long userId);

    // 待支付订单支付：0 -> 1，扣积分并累加课程购买量
    StudentOrder payOrder(Long orderId, Long userId);
    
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