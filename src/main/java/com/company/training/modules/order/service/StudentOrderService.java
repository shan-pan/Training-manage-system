package com.company.training.modules.order.service;

import com.company.training.modules.order.dto.OrderQueryDTO;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.order.vo.OrderDetailVO;
import com.company.training.modules.order.vo.OrderSummaryVO;
import com.company.training.modules.student.vo.CoursePurchasedVO;
import com.company.training.modules.student.vo.PurchaseResultVO;
import com.company.training.modules.student.vo.PurchasedCourseListVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 学生订单/购买用例。
 */
public interface StudentOrderService {

    /** 学生端订单列表（学生本人或教师） */
    List<StudentOrder> getOrderList(Long stuId);

    /** 订单详情（学生本人或教师） */
    OrderDetailVO getOrderDetail(Long orderId);

    /** 学生的订单概要列表 */
    List<OrderSummaryVO> getOrderListWithSummary(Long stuId);

    /** 学生已购课程明细 */
    List<StudentOrderDetail> getPurchasedCourses(Long stuId);

    /** 当前学生是否已购买某课程 */
    CoursePurchasedVO checkCoursePurchasedForCurrentStudent(Long courseId);

    /** 当前学生购买课程 */
    PurchaseResultVO purchaseCourseForCurrentStudent(Long courseId);

    /** 当前学生已购课程 */
    PurchasedCourseListVO getPurchasedCoursesForCurrentStudent();

    /** 当前学生支付待支付订单 */
    StudentOrder payOrder(Long orderId);

    /** 当前学生取消/退款订单 */
    StudentOrder updateOrderStatus(Long orderId, Integer status);

    /** 教师端订单分页 */
    PageInfo<OrderSummaryVO> pageForTeacher(OrderQueryDTO query);
}
