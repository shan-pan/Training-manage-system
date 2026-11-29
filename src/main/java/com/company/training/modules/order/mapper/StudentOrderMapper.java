package com.company.training.modules.order.mapper;

import com.company.training.modules.student.entity.Student;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.order.vo.OrderSummaryVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StudentOrderMapper {
    // 插入订单
    int insert(StudentOrder record);
    
    // 根据学生ID和课程ID查询订单详情
    StudentOrderDetail selectOrderDetailByStuIdAndCourseId(@Param("stuId") Long stuId, @Param("courseId") Long courseId);
    
    // 根据学生ID获取所有购买的课程
    List<StudentOrderDetail> selectPurchasedCoursesByStuId(@Param("stuId") Long stuId);
    
    // 插入订单详情
    int insertOrderDetail(StudentOrderDetail record);
    
    // 根据订单ID查询订单
    StudentOrder selectByOrderId(@Param("orderId") Long orderId);
    
    // 根据学生ID查询订单列表
    List<StudentOrder> selectOrdersByStuId(@Param("stuId") Long stuId);
    
    // 根据订单ID查询订单详情列表
    List<StudentOrderDetail> selectOrderDetailsByOrderId(@Param("orderId") Long orderId);
    
    // 获取订单及其详情信息
    List<OrderSummaryVO> selectOrderWithDetailsByStuId(@Param("stuId") Long stuId);

    // 更新订单状态
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("payType") String payType,
                     @Param("payTime") java.time.LocalDateTime payTime);

    // 教师端全量订单（可按状态/学生过滤）
    List<OrderSummaryVO> selectOrderPage(@Param("status") Integer status,
                                         @Param("stuId") Long stuId);

    // 课程学生名单（购买 + 班级）
    List<Student> selectStudentsByCourseId(@Param("couId") Long couId);
}