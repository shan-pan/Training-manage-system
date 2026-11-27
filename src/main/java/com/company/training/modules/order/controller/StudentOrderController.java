package com.company.training.modules.order.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.student.service.StudentService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提供学生订单接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student/order")
public class StudentOrderController {

    @Autowired
    private StudentOrderMapper orderMapper;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 获取学生订单列表
     */
    @GetMapping("/list/{stuId}")
    public Result<List<StudentOrder>> getOrderList(@PathVariable Long stuId,
                                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(orderMapper.selectOrdersByStuId(stuId));
    }

    /**
     * 获取订单详情（包含订单信息和课程详情）
     */
    @GetMapping("/detail/{orderId}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long orderId,
                                                      HttpServletRequest request) {
        StudentOrder order = orderMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        authUtil.requireSelfOrTeacher(request, order.getStuId());
        List<StudentOrderDetail> details = orderMapper.selectOrderDetailsByOrderId(orderId);
        Map<String, Object> data = new HashMap<>();
        data.put("order", order);
        data.put("details", details);
        return Result.success(data);
    }

    /**
     * 获取订单列表（包含订单概要信息）
     */
    @GetMapping("/list-with-summary/{stuId}")
    public Result<List<Map<String, Object>>> getOrderListWithSummary(@PathVariable Long stuId,
                                                                     HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(orderMapper.selectOrderWithDetailsByStuId(stuId));
    }

    /**
     * 获取学生已购买的课程列表
     */
    @GetMapping("/purchased-courses/{stuId}")
    public Result<List<StudentOrderDetail>> getPurchasedCourses(@PathVariable Long stuId,
                                                                HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(orderMapper.selectPurchasedCoursesByStuId(stuId));
    }

    /**
     * 待支付订单支付：status 0 -> 1
     */
    @PostMapping("/{id}/pay")
    public Result<StudentOrder> payOrder(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireStudent(request);
        return Result.success(studentService.payOrder(id, authUtil.currentUserId(request)));
    }

    /**
     * 学生取消/退款订单：status=2 取消待支付订单，status=3 退款已支付订单
     */
    @PutMapping("/{id}/status")
    public Result<StudentOrder> updateOrderStatus(@PathVariable Long id,
                                                  @RequestBody Map<String, Object> body,
                                                  HttpServletRequest request) {
        authUtil.requireStudent(request);
        Long userId = authUtil.currentUserId(request);
        Object raw = body.get("status");
        if (raw == null) {
            throw new BusinessException("缺少 status 参数");
        }
        int status;
        try {
            status = Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            log.warn("参数格式错误: {}", e.getMessage());
            throw new BusinessException("status 必须为 2 或 3");
        }
        return Result.success(studentService.updateOrderStatus(id, status, userId));
    }
}
