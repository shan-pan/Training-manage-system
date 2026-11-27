package com.company.training.modules.order.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.order.service.StudentCourseCartService;
import com.company.training.common.security.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提供购物车接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
public class StudentCourseCartController {

    @Autowired
    private StudentCourseCartService cartService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 添加课程到购物车
     */
    @PostMapping("/add")
    public Result<Map<String, Object>> addToCart(@RequestBody Map<String, Object> params,
                                                 HttpServletRequest request) {
        Long stuId = parseLong(params.get("stuId"), "stuId");
        authUtil.requireSelfOrTeacher(request, stuId);
        Long couId = parseLong(params.get("couId"), "couId");

        Map<String, Object> addResult = cartService.addToCartWithDetails(stuId, couId);
        if (!Boolean.TRUE.equals(addResult.get("success"))) {
            throw new BusinessException(String.valueOf(addResult.getOrDefault("message", "添加到购物车失败")));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("message", "添加到购物车成功");
        data.put("cartCount", cartService.getCartCount(stuId));
        data.put("courseInfo", addResult.get("courseInfo"));
        return Result.success(data);
    }

    /**
     * 从购物车移除课程
     */
    @DeleteMapping("/remove")
    public Result<Map<String, Object>> removeFromCart(@RequestParam Long stuId, @RequestParam Long couId,
                                                      HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        if (!cartService.removeFromCart(stuId, couId)) {
            throw new BusinessException("移除失败");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("message", "移除成功");
        data.put("cartCount", cartService.getCartCount(stuId));
        return Result.success(data);
    }

    /**
     * 批量从购物车移除课程
     */
    @DeleteMapping("/remove-batch")
    public Result<Map<String, Object>> removeBatchFromCart(@RequestBody Map<String, Object> params,
                                                           HttpServletRequest request) {
        Long stuId = parseLong(params.get("stuId"), "stuId");
        authUtil.requireSelfOrTeacher(request, stuId);
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) params.get("couIds");
        List<Long> couIds = new ArrayList<>();
        if (rawIds != null) {
            for (Object raw : rawIds) {
                couIds.add(parseLong(raw, "couIds"));
            }
        }
        if (!cartService.removeBatchFromCart(stuId, couIds)) {
            throw new BusinessException("批量移除失败");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("message", "批量移除成功");
        data.put("cartCount", cartService.getCartCount(stuId));
        return Result.success(data);
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Map<String, Object>> clearCart(@RequestParam Long stuId,
                                                 HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        cartService.clearCart(stuId);
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("message", "清空购物车成功");
        data.put("cartCount", 0);
        return Result.success(data);
    }

    /**
     * 检查课程是否在购物车中
     */
    @GetMapping("/check")
    public Result<Map<String, Object>> checkInCart(@RequestParam Long stuId, @RequestParam Long couId,
                                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("inCart", cartService.isInCart(stuId, couId));
        return Result.success(data);
    }

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getCartList(@RequestParam Long stuId,
                                                   HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        List<Map<String, Object>> cartList = cartService.getCartList(stuId);
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("data", cartList);
        data.put("count", cartList.size());
        return Result.success(data);
    }

    /**
     * 获取购物车中课程数量
     */
    @GetMapping("/count")
    public Result<Map<String, Object>> getCartCount(@RequestParam Long stuId,
                                                    HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        Map<String, Object> data = new HashMap<>();
        data.put("success", true);
        data.put("count", cartService.getCartCount(stuId));
        return Result.success(data);
    }

    /**
     * 购物车结算（批量购买）
     */
    @PostMapping("/checkout")
    public Result<Map<String, Object>> checkoutCart(@RequestBody Map<String, Object> params,
                                                    HttpServletRequest request) {
        Long stuId = parseLong(params.get("stuId"), "stuId");
        authUtil.requireSelfOrTeacher(request, stuId);
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) params.get("couIds");
        List<Long> couIds = new ArrayList<>();
        if (rawIds != null) {
            for (Object raw : rawIds) {
                couIds.add(parseLong(raw, "couIds"));
            }
        }
        Map<String, Object> checkoutResult = cartService.checkoutCart(stuId, couIds);
        if (!Boolean.TRUE.equals(checkoutResult.get("success"))) {
            throw new BusinessException(String.valueOf(checkoutResult.getOrDefault("message", "结算失败")));
        }
        return Result.success(checkoutResult);
    }

    private Long parseLong(Object value, String field) {
        if (value == null) {
            throw new BusinessException("缺少参数: " + field);
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            log.warn("参数格式错误: {}", e.getMessage());
            throw new BusinessException("参数格式错误: " + field);
        }
    }
}
