package com.company.training.modules.order.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.order.service.StudentCourseCartService;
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
    public Map<String, Object> addToCartWithDetails(Long stuId, Long couId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查是否已在购物车中
            if (isInCart(stuId, couId)) {
                log.debug("加购失败，课程已在购物车: stuId={}, couId={}", stuId, couId);
                result.put("success", false);
                result.put("message", "课程已在购物车中");
                return result;
            }

            // 检查是否已购买
            if (orderMapper.selectOrderDetailByStuIdAndCourseId(stuId, couId) != null) {
                log.info("加购失败，课程已购买: stuId={}, couId={}", stuId, couId);
                result.put("success", false);
                result.put("message", "课程已购买");
                return result;
            }

            // 获取课程信息
            Map<String, Object> courseInfo = courseMapper.selectCourseById(couId);
            if (courseInfo == null) {
                log.warn("加购失败，课程不存在: stuId={}, couId={}", stuId, couId);
                result.put("success", false);
                result.put("message", "课程不存在");
                return result;
            }
            
            StudentCourseCart cart = new StudentCourseCart(stuId, couId);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            cart.setDeleted(0);
            
            if (cartMapper.insert(cart) > 0) {
                log.info("加入购物车: stuId={}, couId={}", stuId, couId);
                result.put("success", true);
                result.put("message", "添加到购物车成功");
                result.put("courseInfo", courseInfo);
            } else {
                result.put("success", false);
                result.put("message", "添加到购物车失败");
            }

        } catch (Exception e) {
            log.error("加入购物车失败: stuId={}, couId={}", stuId, couId, e);
            result.put("success", false);
            result.put("message", "添加到购物车失败：" + e.getMessage());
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
    public List<Map<String, Object>> getCartList(Long stuId) {
        try {
            return cartMapper.selectCartWithCourseInfo(stuId);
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
    public Map<String, Object> checkoutCart(Long stuId, List<Long> couIds) {
        if (couIds == null || couIds.isEmpty()) {
            throw new BusinessException("请选择要购买的课程");
        }
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }

        List<Map<String, Object>> cartItems = getCartList(stuId);
        List<Map<String, Object>> selectedItems = new ArrayList<>();
        List<Long> selectedIds = new ArrayList<>();
        long totalPoints = 0;

        for (Map<String, Object> item : cartItems) {
            Long couId = toLong(item.get("couId"));
            if (couId == null || !couIds.contains(couId)) {
                continue;
            }
            selectedItems.add(item);
            selectedIds.add(couId);
            // 价格单位为元，积分 = 价格 * 10
            totalPoints += toLong(item.get("couPrice")) * 10L;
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

        for (Map<String, Object> item : selectedItems) {
            StudentOrderDetail orderDetail = new StudentOrderDetail();
            orderDetail.setOrderId(order.getId());
            orderDetail.setCouId(toLong(item.get("couId")));
            orderDetail.setCouPrice(toLong(item.get("couPrice")));
            orderDetail.setCouName((String) item.get("couName"));
            orderDetail.setTeaName((String) item.get("teaName"));
            orderDetail.setCouPic((String) item.get("couPic"));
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

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "购买成功");
        result.put("orderId", order.getId());
        result.put("orderCode", order.getCode());
        result.put("totalPoints", totalPoints);
        result.put("remainingPoints", remainingPoints);
        return result;
    }

    private long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
