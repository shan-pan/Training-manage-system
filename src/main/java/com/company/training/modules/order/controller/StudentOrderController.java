package com.company.training.modules.order.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.order.dto.OrderStatusDTO;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.order.service.StudentOrderService;
import com.company.training.modules.order.vo.OrderDetailVO;
import com.company.training.modules.order.vo.OrderSummaryVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供学生订单接口。
 */
@RestController
@RequestMapping("/api/student/order")
public class StudentOrderController {

    @Autowired
    private StudentOrderService orderService;

    /** 获取学生订单列表 */
    @GetMapping("/list/{stuId}")
    public Result<List<StudentOrder>> getOrderList(@PathVariable Long stuId) {
        return Result.success(orderService.getOrderList(stuId));
    }

    /** 获取订单详情（包含订单信息和课程详情） */
    @GetMapping("/detail/{orderId}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable Long orderId) {
        return Result.success(orderService.getOrderDetail(orderId));
    }

    /** 获取订单列表（包含订单概要信息） */
    @GetMapping("/list-with-summary/{stuId}")
    public Result<List<OrderSummaryVO>> getOrderListWithSummary(@PathVariable Long stuId) {
        return Result.success(orderService.getOrderListWithSummary(stuId));
    }

    /** 获取学生已购买的课程列表 */
    @GetMapping("/purchased-courses/{stuId}")
    public Result<List<StudentOrderDetail>> getPurchasedCourses(@PathVariable Long stuId) {
        return Result.success(orderService.getPurchasedCourses(stuId));
    }

    /** 待支付订单支付：status 0 -> 1 */
    @PostMapping("/{id}/pay")
    public Result<StudentOrder> payOrder(@PathVariable Long id) {
        return Result.success(orderService.payOrder(id));
    }

    /** 学生取消/退款订单：status=2 取消待支付订单，status=3 退款已支付订单 */
    @PutMapping("/{id}/status")
    public Result<StudentOrder> updateOrderStatus(@PathVariable Long id,
                                                  @Valid @RequestBody OrderStatusDTO dto) {
        return Result.success(orderService.updateOrderStatus(id, dto.getStatus()));
    }
}
