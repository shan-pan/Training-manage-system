package com.company.training.modules.order.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.order.service.StudentCourseCartService;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.order.vo.AddToCartVO;
import com.company.training.modules.order.vo.CartCheckVO;
import com.company.training.modules.order.vo.CartCountVO;
import com.company.training.modules.order.vo.CartCourseVO;
import com.company.training.modules.order.vo.CartItemVO;
import com.company.training.modules.order.vo.CartListVO;
import com.company.training.modules.order.vo.CartOperationVO;
import com.company.training.modules.order.vo.CheckoutVO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.order.entity.StudentCourseCart;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.order.mapper.StudentCourseCartMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class StudentCourseCartServiceImpl implements StudentCourseCartService {
    
    @Autowired
    private StudentCourseCartMapper cartMapper;
    
    @Autowired
    private StudentOrderMapper orderMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public boolean addToCart(Long stuId, Long couId) {
        try {
            // 检查是否已在购物车中
            if (isInCart(stuId, couId)) {
                log.debug("加购失败，课程已在购物车: stuId={}, couId={}", stuId, couId);
                return false; // 已在购物车中
            }

            // 检查是否已购买
            if (orderMapper.selectOrderDetailByStuIdAndCourseId(stuId, couId) != null) {
                log.info("加购失败，课程已购买: stuId={}, couId={}", stuId, couId);
                return false; // 已购买，不能加入购物车
            }

            StudentCourseCart cart = new StudentCourseCart(stuId, couId);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            cart.setDeleted(0);

            boolean success = cartMapper.insert(cart) > 0;
            log.info("加入购物车: stuId={}, couId={}, success={}", stuId, couId, success);
            return success;
        } catch (Exception e) {
            log.error("加入购物车失败: stuId={}, couId={}", stuId, couId, e);
            return false;
        }
    }
    
    @Override
    public AddToCartVO addToCartWithDetails(Long stuId, Long couId) {
        AddToCartVO result = new AddToCartVO();

        try {
            // 检查是否已在购物车中
            if (isInCart(stuId, couId)) {
                log.debug("加购失败，课程已在购物车: stuId={}, couId={}", stuId, couId);
                result.setSuccess(false);
                result.setMessage("课程已在购物车中");
                return result;
            }

            // 检查是否已购买
            if (orderMapper.selectOrderDetailByStuIdAndCourseId(stuId, couId) != null) {
                log.info("加购失败，课程已购买: stuId={}, couId={}", stuId, couId);
                result.setSuccess(false);
                result.setMessage("课程已购买");
                return result;
            }

            // 获取课程信息
            Map<String, Object> courseInfo = courseMapper.selectCourseById(couId);
            if (courseInfo == null) {
                log.warn("加购失败，课程不存在: stuId={}, couId={}", stuId, couId);
                result.setSuccess(false);
                result.setMessage("课程不存在");
                return result;
            }

            StudentCourseCart cart = new StudentCourseCart(stuId, couId);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            cart.setDeleted(0);

            if (cartMapper.insert(cart) > 0) {
                log.info("加入购物车: stuId={}, couId={}", stuId, couId);
                result.setSuccess(true);
                result.setMessage("添加到购物车成功");
                result.setCourseInfo(CartCourseVO.fromMap(courseInfo));
            } else {
                result.setSuccess(false);
                result.setMessage("添加到购物车失败");
            }

        } catch (Exception e) {
            log.error("加入购物车失败: stuId={}, couId={}", stuId, couId, e);
            result.setSuccess(false);
            result.setMessage("添加到购物车失败：" + e.getMessage());
        }

        return result;
    }
    
    @Override
    public boolean removeFromCart(Long stuId, Long couId) {
        try {
            boolean success = cartMapper.deleteByStudentAndCourse(stuId, couId) > 0;
            log.info("移出购物车: stuId={}, couId={}, success={}", stuId, couId, success);
            return success;
        } catch (Exception e) {
            log.error("移出购物车失败: stuId={}, couId={}", stuId, couId, e);
            return false;
        }
    }
    
    @Override
    public boolean removeBatchFromCart(Long stuId, List<Long> couIds) {
        try {
            if (couIds == null || couIds.isEmpty()) {
                return false;
            }
            boolean success = cartMapper.deleteBatchByStudentAndCourses(stuId, couIds) > 0;
            log.info("批量移出购物车: stuId={}, courseIds={}, success={}", stuId, couIds, success);
            return success;
        } catch (Exception e) {
            log.error("批量移出购物车失败: stuId={}, courseIds={}", stuId, couIds, e);
            return false;
        }
    }
    
    @Override
    public boolean clearCart(Long stuId) {
        try {
            boolean success = cartMapper.deleteAllByStudent(stuId) >= 0; // 即使没有数据也算成功
            log.info("清空购物车: stuId={}, success={}", stuId, success);
            return success;
        } catch (Exception e) {
            log.error("清空购物车失败: stuId={}", stuId, e);
            return false;
        }
    }
    
    @Override
    public boolean isInCart(Long stuId, Long couId) {
        try {
            return cartMapper.selectByStudentAndCourse(stuId, couId) != null;
        } catch (Exception e) {
            log.error("查询购物车状态失败: stuId={}, couId={}", stuId, couId, e);
            return false;
        }
    }

    @Override
    public List<CartItemVO> getCartList(Long stuId) {
        try {
            List<Map<String, Object>> rows = cartMapper.selectCartWithCourseInfo(stuId);
            List<CartItemVO> result = new ArrayList<>();
            if (rows != null) {
                for (Map<String, Object> row : rows) {
                    result.add(CartItemVO.fromMap(row));
                }
            }
            return result;
        } catch (Exception e) {
            log.error("查询购物车列表失败: stuId={}", stuId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public int getCartCount(Long stuId) {
        try {
            return cartMapper.countByStudent(stuId);
        } catch (Exception e) {
            log.error("查询购物车数量失败: stuId={}", stuId, e);
            return 0;
        }
    }
    
    @Override
    @Transactional
    public CheckoutVO checkoutCart(Long stuId, List<Long> couIds) {
        if (couIds == null || couIds.isEmpty()) {
            throw new BusinessException("请选择要购买的课程");
        }
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }

        List<CartItemVO> cartItems = getCartList(stuId);
        List<CartItemVO> selectedItems = new ArrayList<>();
        List<Long> selectedIds = new ArrayList<>();
        long totalPoints = 0;

        for (CartItemVO item : cartItems) {
            Long couId = item.getCouId();
            if (couId == null || !couIds.contains(couId)) {
                continue;
            }
            selectedItems.add(item);
            selectedIds.add(couId);
            // 价格单位为元，积分 = 价格 * 10
            totalPoints += priceAsLong(item) * 10L;
        }

        if (selectedItems.isEmpty()) {
            throw new BusinessException("选择的课程不在购物车中");
        }

        // 防止重复购买
        for (Long couId : selectedIds) {
            if (orderMapper.selectOrderDetailByStuIdAndCourseId(stuId, couId) != null) {
                throw new BusinessException("已购买课程，请刷新购物车");
            }
        }

        // 统一走积分账本：扣分、写明细、写每日汇总；失败会抛异常并回滚
        scoreService.award(stuId, -totalPoints, "消费", "购物车结算");

        StudentOrder order = new StudentOrder();
        order.setCode("ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
        order.setStuId(stuId);
        order.setAmount(totalPoints);
        order.setAmountUnit("points");
        order.setStatus(1);
        order.setPayType("points");
        order.setPayTime(LocalDateTime.now());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);
        if (orderMapper.insert(order) <= 0) {
            throw new BusinessException("创建订单失败");
        }

        for (CartItemVO item : selectedItems) {
            StudentOrderDetail orderDetail = new StudentOrderDetail();
            orderDetail.setOrderId(order.getId());
            orderDetail.setCouId(item.getCouId());
            orderDetail.setCouPrice(priceAsLong(item));
            orderDetail.setCouName(item.getCouName());
            orderDetail.setTeaName(item.getTeaName());
            orderDetail.setCouPic(item.getCouPic());
            orderDetail.setCreateTime(LocalDateTime.now());
            orderDetail.setUpdateTime(LocalDateTime.now());
            orderDetail.setDeleted(0);
            if (orderMapper.insertOrderDetail(orderDetail) <= 0) {
                throw new BusinessException("创建订单详情失败");
            }
        }

        for (Long couId : selectedIds) {
            courseMapper.incrementPurchaseCount(couId);
        }
        removeBatchFromCart(stuId, selectedIds);
        messageService.sendToStudent(stuId, 2, order.getId(), "订单 " + order.getCode() + " 支付成功");

        long remainingPoints = scoreService.getScore(stuId);
        log.info("购物车结算: stuId={}, courseIds={}, totalPoints={}, orderId={}, remainingPoints={}",
                stuId, selectedIds, totalPoints, order.getId(), remainingPoints);

        CheckoutVO result = new CheckoutVO();
        result.setSuccess(true);
        result.setMessage("购买成功");
        result.setOrderId(order.getId());
        result.setOrderCode(order.getCode());
        result.setTotalPoints(totalPoints);
        result.setRemainingPoints(remainingPoints);
        return result;
    }

    @Override
    public AddToCartVO addToCartForCurrentStudent(Long couId) {
        Long stuId = authUtil.currentStudentId();
        AddToCartVO addResult = addToCartWithDetails(stuId, couId);
        if (!Boolean.TRUE.equals(addResult.getSuccess())) {
            throw new BusinessException(
                    addResult.getMessage() != null ? addResult.getMessage() : "添加到购物车失败");
        }
        AddToCartVO data = new AddToCartVO();
        data.setSuccess(true);
        data.setMessage("添加到购物车成功");
        data.setCartCount(getCartCount(stuId));
        data.setCourseInfo(addResult.getCourseInfo());
        return data;
    }

    @Override
    public CartOperationVO removeFromCurrentStudentCart(Long couId) {
        Long stuId = authUtil.currentStudentId();
        if (!removeFromCart(stuId, couId)) {
            throw new BusinessException("移除失败");
        }
        return operation("移除成功", getCartCount(stuId));
    }

    @Override
    public CartOperationVO removeBatchFromCurrentStudentCart(List<Long> couIds) {
        Long stuId = authUtil.currentStudentId();
        if (!removeBatchFromCart(stuId, couIds)) {
            throw new BusinessException("批量移除失败");
        }
        return operation("批量移除成功", getCartCount(stuId));
    }

    @Override
    public CartOperationVO clearCurrentStudentCart() {
        Long stuId = authUtil.currentStudentId();
        clearCart(stuId);
        return operation("清空购物车成功", 0);
    }

    @Override
    public CartCheckVO checkForCurrentStudent(Long couId) {
        Long stuId = authUtil.currentStudentId();
        CartCheckVO data = new CartCheckVO();
        data.setSuccess(true);
        data.setInCart(isInCart(stuId, couId));
        return data;
    }

    @Override
    public CartListVO listForCurrentStudent() {
        Long stuId = authUtil.currentStudentId();
        List<CartItemVO> cartList = getCartList(stuId);
        CartListVO data = new CartListVO();
        data.setSuccess(true);
        data.setData(cartList);
        data.setCount(cartList.size());
        return data;
    }

    @Override
    public CartCountVO countForCurrentStudent() {
        Long stuId = authUtil.currentStudentId();
        CartCountVO data = new CartCountVO();
        data.setSuccess(true);
        data.setCount(getCartCount(stuId));
        return data;
    }

    @Override
    @Transactional
    public CheckoutVO checkoutForCurrentStudent(List<Long> couIds) {
        return checkoutCart(authUtil.currentStudentId(), couIds);
    }

    private CartOperationVO operation(String message, Integer cartCount) {
        CartOperationVO data = new CartOperationVO();
        data.setSuccess(true);
        data.setMessage(message);
        data.setCartCount(cartCount);
        return data;
    }

    private long priceAsLong(CartItemVO item) {
        return item.getCouPrice() == null ? 0L : item.getCouPrice().longValue();
    }
}
