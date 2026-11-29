package com.company.training.modules.order.service;

import com.company.training.modules.order.entity.StudentCourseCart;
import com.company.training.modules.order.vo.AddToCartVO;
import com.company.training.modules.order.vo.CartCheckVO;
import com.company.training.modules.order.vo.CartCountVO;
import com.company.training.modules.order.vo.CartItemVO;
import com.company.training.modules.order.vo.CartListVO;
import com.company.training.modules.order.vo.CartOperationVO;
import com.company.training.modules.order.vo.CheckoutVO;

import java.util.List;

public interface StudentCourseCartService {
    
    /**
     * 添加课程到购物车
     * @param stuId 学生ID
     * @param couId 课程ID
     * @return 操作结果
     */
    boolean addToCart(Long stuId, Long couId);
    
    /**
     * 添加课程到购物车并返回详细信息
     * @param stuId 学生ID
     * @param couId 课程ID
     * @return 包含操作结果和课程信息的结果对象
     */
    AddToCartVO addToCartWithDetails(Long stuId, Long couId);
    
    /**
     * 从购物车移除课程
     * @param stuId 学生ID
     * @param couId 课程ID
     * @return 操作结果
     */
    boolean removeFromCart(Long stuId, Long couId);
    
    /**
     * 批量从购物车移除课程
     * @param stuId 学生ID
     * @param couIds 课程ID列表
     * @return 操作结果
     */
    boolean removeBatchFromCart(Long stuId, List<Long> couIds);
    
    /**
     * 清空购物车
     * @param stuId 学生ID
     * @return 操作结果
     */
    boolean clearCart(Long stuId);
    
    /**
     * 检查课程是否在购物车中
     * @param stuId 学生ID
     * @param couId 课程ID
     * @return 是否在购物车中
     */
    boolean isInCart(Long stuId, Long couId);
    
    /**
     * 获取购物车列表（包含课程详细信息）
     * @param stuId 学生ID
     * @return 购物车列表
     */
    List<CartItemVO> getCartList(Long stuId);
    
    /**
     * 获取购物车中课程数量
     * @param stuId 学生ID
     * @return 课程数量
     */
    int getCartCount(Long stuId);
    
    /**
     * 购物车结算（批量购买）
     * @param stuId 学生ID
     * @param couIds 要购买的课程ID列表
     * @return 结算结果
     */
    CheckoutVO checkoutCart(Long stuId, List<Long> couIds);

    // -------------------- Controller 用例：当前登录学生 --------------------

    /** 添加课程到当前学生购物车 */
    AddToCartVO addToCartForCurrentStudent(Long couId);

    /** 从当前学生购物车移除课程 */
    CartOperationVO removeFromCurrentStudentCart(Long couId);

    /** 批量从当前学生购物车移除课程 */
    CartOperationVO removeBatchFromCurrentStudentCart(List<Long> couIds);

    /** 清空当前学生购物车 */
    CartOperationVO clearCurrentStudentCart();

    /** 检查课程是否在当前学生购物车中 */
    CartCheckVO checkForCurrentStudent(Long couId);

    /** 当前学生购物车列表 */
    CartListVO listForCurrentStudent();

    /** 当前学生购物车课程数量 */
    CartCountVO countForCurrentStudent();

    /** 当前学生购物车结算 */
    CheckoutVO checkoutForCurrentStudent(List<Long> couIds);
}