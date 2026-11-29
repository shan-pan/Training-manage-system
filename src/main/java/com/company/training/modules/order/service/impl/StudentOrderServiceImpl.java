package com.company.training.modules.order.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.learning.service.ScoreService;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.order.dto.OrderQueryDTO;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.order.service.StudentOrderService;
import com.company.training.modules.order.vo.CartCourseVO;
import com.company.training.modules.order.vo.OrderDetailVO;
import com.company.training.modules.order.vo.OrderSummaryVO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.student.vo.CoursePurchasedVO;
import com.company.training.modules.student.vo.PurchaseResultVO;
import com.company.training.modules.student.vo.PurchasedCourseListVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class StudentOrderServiceImpl implements StudentOrderService {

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
    public List<StudentOrder> getOrderList(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return orderMapper.selectOrdersByStuId(stuId);
    }

    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        StudentOrder order = orderMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        authUtil.requireSelfOrTeacher(order.getStuId());
        return buildDetail(order);
    }

    @Override
    public List<OrderSummaryVO> getOrderListWithSummary(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return orderMapper.selectOrderWithDetailsByStuId(stuId);
    }

    @Override
    public List<StudentOrderDetail> getPurchasedCourses(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return orderMapper.selectPurchasedCoursesByStuId(stuId);
    }

    @Override
    public CoursePurchasedVO checkCoursePurchasedForCurrentStudent(Long courseId) {
        Long stuId = authUtil.currentStudentId();
        return new CoursePurchasedVO(checkCoursePurchased(stuId, courseId));
    }

    @Override
    @Transactional
    public PurchaseResultVO purchaseCourseForCurrentStudent(Long courseId) {
        Long stuId = authUtil.currentStudentId();
        CartCourseVO course = CartCourseVO.fromMap(courseMapper.selectCourseById(courseId));
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (course.getStatus() != null && course.getStatus() != 1) {
            throw new BusinessException(400, "课程未上架，无法购买");
        }
        long coursePrice = course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L;
        String coursePic = course.getCouPic() != null ? course.getCouPic() : "";

        purchaseCourse(stuId, courseId, coursePrice, course.getCouName(),
                course.getTeaName(), coursePic);

        PurchaseResultVO result = new PurchaseResultVO();
        result.setSuccess(true);
        result.setMessage("购买成功");
        return result;
    }

    @Override
    public PurchasedCourseListVO getPurchasedCoursesForCurrentStudent() {
        Long stuId = authUtil.currentStudentId();
        List<StudentOrderDetail> list = orderMapper.selectPurchasedCoursesByStuId(stuId);
        PurchasedCourseListVO result = new PurchasedCourseListVO();
        result.setData(list);
        result.setTotal(list == null ? 0 : list.size());
        return result;
    }

    @Override
    @Transactional
    public StudentOrder payOrder(Long orderId) {
        Long userId = authUtil.currentUserId();
        StudentOrder order = orderMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        Student student = studentMapper.findByUserId(userId);
        if (student == null || !student.getId().equals(order.getStuId())) {
            throw new BusinessException(403, "无权操作该订单");
        }
        if (order.getStatus() == null || order.getStatus() != 0) {
            throw new BusinessException("只有待支付订单可以支付");
        }
        if (!"points".equals(order.getAmountUnit())) {
            throw new BusinessException("该订单金额单位不支持积分支付");
        }

        long points = order.getAmount() != null ? order.getAmount() : 0L;
        scoreService.award(student.getId(), -points, "消费", "订单支付：" + order.getCode());
        if (orderMapper.updateStatus(orderId, 1, "points", LocalDateTime.now()) <= 0) {
            throw new BusinessException("订单支付失败");
        }

        List<StudentOrderDetail> details = orderMapper.selectOrderDetailsByOrderId(orderId);
        for (StudentOrderDetail detail : details) {
            courseMapper.incrementPurchaseCount(detail.getCouId());
        }
        messageService.sendToStudent(student.getId(), 2, orderId, "订单 " + order.getCode() + " 支付成功");
        log.info("订单支付: stuId={}, orderId={}, points={}", student.getId(), orderId, points);
        return orderMapper.selectByOrderId(orderId);
    }

    @Override
    @Transactional
    public StudentOrder updateOrderStatus(Long orderId, Integer status) {
        Long userId = authUtil.currentUserId();
        StudentOrder order = orderMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        Student student = studentMapper.findByUserId(userId);
        if (student == null || !student.getId().equals(order.getStuId())) {
            throw new BusinessException(403, "无权操作该订单");
        }
        if (status == null) {
            throw new BusinessException("缺少 status 参数");
        }

        if (status == 2) {
            if (order.getStatus() == null || order.getStatus() != 0) {
                throw new BusinessException("只有待支付订单可以取消");
            }
        } else if (status == 3) {
            if (order.getStatus() == null || order.getStatus() != 1) {
                throw new BusinessException("只有已支付订单可以退款");
            }
            if (!"points".equals(order.getAmountUnit())) {
                throw new BusinessException("该订单金额单位不支持退款");
            }
            long refund = order.getAmount() != null ? order.getAmount() : 0L;
            scoreService.award(student.getId(), refund, "退款", "订单退款：" + order.getCode());
        } else {
            throw new BusinessException("不支持的状态值，仅支持 2(取消) 或 3(退款)");
        }

        order.setStatus(status);
        if (orderMapper.updateStatus(orderId, status, order.getPayType(), order.getPayTime()) <= 0) {
            throw new BusinessException("更新订单状态失败");
        }
        messageService.sendToStudent(student.getId(), 2, orderId,
                status == 3 ? "订单 " + order.getCode() + " 已退款" : "订单 " + order.getCode() + " 已取消");
        log.info("订单状态变更: stuId={}, orderId={}, status={}", student.getId(), orderId, status);
        return orderMapper.selectByOrderId(orderId);
    }

    @Override
    public PageInfo<OrderSummaryVO> pageForTeacher(OrderQueryDTO query) {
        authUtil.requireTeacher();
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<OrderSummaryVO> list = orderMapper.selectOrderPage(query.getStatus(), query.getStuId());
        return new PageInfo<>(list);
    }

    private OrderDetailVO buildDetail(StudentOrder order) {
        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(order);
        detail.setDetails(orderMapper.selectOrderDetailsByOrderId(order.getId()));
        return detail;
    }

    private boolean checkCoursePurchased(Long stuId, Long courseId) {
        return orderMapper.selectOrderDetailByStuIdAndCourseId(stuId, courseId) != null;
    }

    private boolean purchaseCourse(Long stuId, Long courseId, Long coursePrice, String courseName,
                                     String teacherName, String coursePic) {
        if (checkCoursePurchased(stuId, courseId)) {
            throw new BusinessException(400, "已经购买过该课程");
        }
        Student student = studentMapper.selectByPrimaryKey(stuId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }
        if (coursePrice == null || coursePrice < 0) {
            throw new BusinessException(400, "课程价格不合法");
        }

        long pointsRequired = coursePrice * 10L;
        scoreService.award(stuId, -pointsRequired, "消费", "购买课程：" + courseName);

        StudentOrder order = new StudentOrder();
        order.setCode("ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
        order.setStuId(stuId);
        order.setAmount(pointsRequired);
        order.setAmountUnit("points");
        order.setStatus(1);
        order.setPayType("points");
        order.setPayTime(LocalDateTime.now());
        if (orderMapper.insert(order) <= 0) {
            throw new BusinessException("创建订单失败");
        }

        StudentOrderDetail orderDetail = new StudentOrderDetail();
        orderDetail.setOrderId(order.getId());
        orderDetail.setCouId(courseId);
        orderDetail.setCouPrice(coursePrice);
        orderDetail.setCouName(courseName);
        orderDetail.setTeaName(teacherName);
        orderDetail.setCouPic(coursePic);
        if (orderMapper.insertOrderDetail(orderDetail) <= 0) {
            throw new BusinessException("创建订单详情失败");
        }

        courseMapper.incrementPurchaseCount(courseId);
        messageService.sendToStudent(stuId, 2, order.getId(), "订单 " + order.getCode() + " 支付成功");
        log.info("立即购买: stuId={}, courseId={}, points={}, orderId={}",
                stuId, courseId, pointsRequired, order.getId());
        return true;
    }
}
