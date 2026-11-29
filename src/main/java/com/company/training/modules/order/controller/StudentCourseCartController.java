package com.company.training.modules.order.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.order.dto.AddToCartDTO;
import com.company.training.modules.order.dto.CartBatchDTO;
import com.company.training.modules.order.service.StudentCourseCartService;
import com.company.training.modules.order.vo.AddToCartVO;
import com.company.training.modules.order.vo.CartCheckVO;
import com.company.training.modules.order.vo.CartCountVO;
import com.company.training.modules.order.vo.CartListVO;
import com.company.training.modules.order.vo.CartOperationVO;
import com.company.training.modules.order.vo.CheckoutVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供购物车接口。
 */
@RestController
@RequestMapping("/api/cart")
public class StudentCourseCartController {

    @Autowired
    private StudentCourseCartService cartService;

    /** 添加课程到购物车 */
    @PostMapping("/add")
    public Result<AddToCartVO> addToCart(@Valid @RequestBody AddToCartDTO dto) {
        return Result.success(cartService.addToCartForCurrentStudent(dto.getCouId()));
    }

    /** 从购物车移除课程 */
    @DeleteMapping("/remove")
    public Result<CartOperationVO> removeFromCart(@RequestParam Long couId) {
        return Result.success(cartService.removeFromCurrentStudentCart(couId));
    }

    /** 批量从购物车移除课程 */
    @DeleteMapping("/remove-batch")
    public Result<CartOperationVO> removeBatchFromCart(@Valid @RequestBody CartBatchDTO dto) {
        return Result.success(cartService.removeBatchFromCurrentStudentCart(dto.getCouIds()));
    }

    /** 清空购物车 */
    @DeleteMapping("/clear")
    public Result<CartOperationVO> clearCart() {
        return Result.success(cartService.clearCurrentStudentCart());
    }

    /** 检查课程是否在购物车中 */
    @GetMapping("/check")
    public Result<CartCheckVO> checkInCart(@RequestParam Long couId) {
        return Result.success(cartService.checkForCurrentStudent(couId));
    }

    /** 获取购物车列表 */
    @GetMapping("/list")
    public Result<CartListVO> getCartList() {
        return Result.success(cartService.listForCurrentStudent());
    }

    /** 获取购物车中课程数量 */
    @GetMapping("/count")
    public Result<CartCountVO> getCartCount() {
        return Result.success(cartService.countForCurrentStudent());
    }

    /** 购物车结算（批量购买） */
    @PostMapping("/checkout")
    public Result<CheckoutVO> checkoutCart(@Valid @RequestBody CartBatchDTO dto) {
        return Result.success(cartService.checkoutForCurrentStudent(dto.getCouIds()));
    }
}
