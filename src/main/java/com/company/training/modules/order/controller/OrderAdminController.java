package com.company.training.modules.order.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 教师端订单查询。
 */
@Slf4j
@RestController
@RequestMapping("/api/order")
public class OrderAdminController {

    private final StudentOrderMapper orderMapper;
    private final AuthUtil authUtil;

    public OrderAdminController(StudentOrderMapper orderMapper, AuthUtil authUtil) {
        this.orderMapper = orderMapper;
        this.authUtil = authUtil;
    }

    @GetMapping("/list")
    public Result<PageInfo<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long stuId,
            HttpServletRequest request) {
        authUtil.requireTeacher(request);
        PageHelper.startPage(pageNum, pageSize);
        List<Map<String, Object>> list = orderMapper.selectOrderPage(status, stuId);
        return Result.success(new PageInfo<>(list));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        StudentOrder order = orderMapper.selectByOrderId(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        List<StudentOrderDetail> details = orderMapper.selectOrderDetailsByOrderId(id);
        return Result.success(Map.of("order", order, "details", details));
    }
}
