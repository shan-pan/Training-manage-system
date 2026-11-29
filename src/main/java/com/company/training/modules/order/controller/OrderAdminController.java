package com.company.training.modules.order.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.order.dto.OrderQueryDTO;
import com.company.training.modules.order.service.StudentOrderService;
import com.company.training.modules.order.vo.OrderDetailVO;
import com.company.training.modules.order.vo.OrderSummaryVO;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师端订单查询。
 */
@RestController
@RequestMapping("/api/order")
public class OrderAdminController {

    @Autowired
    private StudentOrderService orderService;

    @GetMapping("/list")
    public Result<PageInfo<OrderSummaryVO>> list(OrderQueryDTO query) {
        return Result.success(orderService.pageForTeacher(query));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }
}
