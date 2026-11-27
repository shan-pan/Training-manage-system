package com.company.training.modules.student.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.auth.mapper.UserMapper;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.learning.service.ScoreService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private StudentOrderMapper studentOrderMapper;
    
    @Autowired
    private StudentClassMapper studentClassMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CheckinService checkinService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private MessageService messageService;

    @Override
    public List<StudentVO> getAllActiveStudents() {
        return studentMapper.selectAllActiveStudentVOs();
    }

    @Override
    public PageInfo<StudentVO> getStudentList(StudentQueryVO queryVO) {
        PageHelper.startPage(queryVO.getPageNum(), queryVO.getPageSize());
        List<StudentVO> list = studentMapper.selectVOByCondition(queryVO);
        // 打卡记录以签到服务为事实来源，按本周实时计算
        LocalDate today = LocalDate.now();
        list.forEach(student -> student.setClock(checkinService.weekClock(student.getId(), today)));
        return new PageInfo<>(list);
    }

    @Override
    public boolean saveStudent(Student student) {
        return studentMapper.insert(student) > 0;
    }

    @Override
    public boolean updateStudent(Student student) {
        return studentMapper.updateByPrimaryKey(student) > 0;
    }

    @Override
    public boolean deleteStudent(Long id) {
        return studentMapper.logicalDeleteByPrimaryKey(id) > 0;
    }

    @Override
    public StudentVO getStudentById(Long id) {
        StudentVO student = studentMapper.selectVOByPrimaryKey(id);
        if (student != null) {
            LocalDate today = LocalDate.now();
            student.setClock(checkinService.weekClock(student.getId(), today));
            student.setCheckinDate(checkinService.canCheckinToday(student.getId()) ? null : today.toString());
        }
        return student;
    }

    @Override
    public Student getStudentByUserId(Long userId) {
        return studentMapper.findByUserId(userId);
    }

    @Override
    public StudentVO getStudentProfile(Long userId) {
        StudentVO student = studentMapper.selectVOByUserId(userId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }
        // clock 以签到服务为事实来源，按本周实时计算
        LocalDate today = LocalDate.now();
        student.setClock(checkinService.weekClock(student.getId(), today));
        student.setCheckinDate(checkinService.canCheckinToday(student.getId()) ? null : today.toString());
        return student;
    }

    @Override
    @Transactional
    public StudentVO updateStudentProfile(Long userId, StudentProfileDTO profileDTO) {
        Student student = studentMapper.findByUserId(userId);
        if (student == null) {
            throw new BusinessException(404, "学生信息不存在");
        }
        student.setStuName(profileDTO.getStuName());
        student.setDepartment(profileDTO.getDepartment());
        student.setPhone(profileDTO.getPhone());
        student.setEmail(profileDTO.getEmail());
        if (studentMapper.updateProfile(student) <= 0) {
            throw new BusinessException("更新学生资料失败");
        }

        if (profileDTO.getPic() != null && !profileDTO.getPic().isBlank()) {
            User user = new User();
            user.setId(userId);
            user.setPic(profileDTO.getPic());
            userMapper.updateUserProfile(user);
        }

        return getStudentProfile(userId);
    }

    @Override
    public boolean checkCoursePurchased(Long stuId, Long courseId) {
        StudentOrderDetail orderDetail = studentOrderMapper.selectOrderDetailByStuIdAndCourseId(stuId, courseId);
        return orderDetail != null;
    }

    @Override
    @Transactional
    public boolean purchaseCourse(Long stuId, Long courseId, Long coursePrice, String courseName,
                                  String teacherName, String coursePic) {
        // 检查是否已经购买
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

        // 价格转换为积分：1元 = 10积分；扣减失败会抛“积分不足”并回滚整个事务
        long pointsRequired = coursePrice * 10L;
        scoreService.award(stuId, -pointsRequired, "消费", "购买课程：" + courseName);

        // 创建订单
        StudentOrder order = new StudentOrder();
        order.setCode("ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
        order.setStuId(stuId);
        order.setAmount(pointsRequired); // order.amount 统一存积分
        order.setAmountUnit("points");
        order.setStatus(1);
        order.setPayType("points");
        order.setPayTime(LocalDateTime.now());
        if (studentOrderMapper.insert(order) <= 0) {
            throw new BusinessException("创建订单失败");
        }

        // 创建订单详情
        StudentOrderDetail orderDetail = new StudentOrderDetail();
        orderDetail.setOrderId(order.getId());
        orderDetail.setCouId(courseId);
        orderDetail.setCouPrice(coursePrice);
        orderDetail.setCouName(courseName);
        orderDetail.setTeaName(teacherName);
        orderDetail.setCouPic(coursePic);
        if (studentOrderMapper.insertOrderDetail(orderDetail) <= 0) {
            throw new BusinessException("创建订单详情失败");
        }

        courseMapper.incrementPurchaseCount(courseId);
        messageService.sendToStudent(stuId, 2, order.getId(), "订单 " + order.getCode() + " 支付成功");
        log.info("立即购买: stuId={}, courseId={}, points={}, orderId={}",
                stuId, courseId, pointsRequired, order.getId());
        return true;
    }

    @Override
    public List<StudentOrderDetail> getPurchasedCourses(Long stuId) {
        return studentOrderMapper.selectPurchasedCoursesByStuId(stuId);
    }

    @Override
    @Transactional
    public StudentOrder payOrder(Long orderId, Long userId) {
        StudentOrder order = studentOrderMapper.selectByOrderId(orderId);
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
        if (studentOrderMapper.updateStatus(orderId, 1, "points", LocalDateTime.now()) <= 0) {
            throw new BusinessException("订单支付失败");
        }

        List<StudentOrderDetail> details = studentOrderMapper.selectOrderDetailsByOrderId(orderId);
        for (StudentOrderDetail detail : details) {
            courseMapper.incrementPurchaseCount(detail.getCouId());
        }
        messageService.sendToStudent(student.getId(), 2, orderId, "订单 " + order.getCode() + " 支付成功");
        log.info("订单支付: stuId={}, orderId={}, points={}", student.getId(), orderId, points);
        return studentOrderMapper.selectByOrderId(orderId);
    }

    @Override
    @Transactional
    public StudentOrder updateOrderStatus(Long orderId, Integer status, Long userId) {
        StudentOrder order = studentOrderMapper.selectByOrderId(orderId);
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
        if (studentOrderMapper.updateStatus(orderId, status, order.getPayType(), order.getPayTime()) <= 0) {
            throw new BusinessException("更新订单状态失败");
        }
        messageService.sendToStudent(student.getId(), 2, orderId,
                status == 3 ? "订单 " + order.getCode() + " 已退款" : "订单 " + order.getCode() + " 已取消");
        log.info("订单状态变更: stuId={}, orderId={}, status={}", student.getId(), orderId, status);
        return studentOrderMapper.selectByOrderId(orderId);
    }
    
    @Override
    public CheckinResultDTO performCheckin(Long stuId) {
        return checkinService.checkin(stuId);
    }

    @Override
    public boolean canCheckinToday(Long stuId) {
        return checkinService.canCheckinToday(stuId);
    }

    @Override
    @Transactional
    public void addPoints(Long stuId, Long points) {
        if (points == null || points == 0) {
            return;
        }
        scoreService.award(stuId, points, "系统", "手动调整积分");
    }
    
    @Override
    public List<TrainingClass> getClassesByStudentId(Long studentId) {
        try {
            return studentClassMapper.findClassesByStudentId(studentId);
        } catch (Exception e) {
            log.error("查询学生班级失败: studentId={}", studentId, e);
            return List.of();
        }
    }

    @Override
    public List<ClassCourseVO> getClassCoursesByStudentId(Long studentId) {
        try {
            return studentClassMapper.findClassCoursesByStudentId(studentId);
        } catch (Exception e) {
            log.error("查询学生班级课程失败: studentId={}", studentId, e);
            return List.of();
        }
    }

    @Transactional
    @Override
    public Student saveStudentWithUser(StudentUserDTO studentUserDTO) {
        // 1. 重名校验：包含逻辑删除用户，避免与 uk_username 冲突
        if (userMapper.countByUsername(studentUserDTO.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();

        // 2. 保存用户（role=1，密码 BCrypt 存储）
        User newUser = new User();
        newUser.setUsername(studentUserDTO.getUsername());
        newUser.setPassword(passwordEncoder.encode(studentUserDTO.getPassword()));
        newUser.setRole(1);
        newUser.setPic(null);
        newUser.setCreateTime(now);
        newUser.setDeleted(0);
        newUser.setUpdateTime(now);
        if (userMapper.insert(newUser) <= 0 || newUser.getId() == null) {
            throw new BusinessException("创建用户失败");
        }

        // 3. 保存学生（显式 insert 不会使用 DB 默认值，这里补默认值）
        Student student = new Student();
        student.setUserId(newUser.getId());
        student.setStuName(studentUserDTO.getStuName());
        student.setStuStudyTime(studentUserDTO.getStuStudyTime() != null ? studentUserDTO.getStuStudyTime() : 0L);
        student.setStuScore(studentUserDTO.getStuScore() != null ? studentUserDTO.getStuScore() : 100L);
        student.setDepartment(studentUserDTO.getDepartment());
        student.setPhone(studentUserDTO.getPhone());
        student.setEmail(studentUserDTO.getEmail());
        student.setClock(studentUserDTO.getClock() != null ? studentUserDTO.getClock() : "0000000");
        student.setUpdateTime(now);
        student.setCreateTime(now);
        if (studentMapper.insert(student) <= 0 || student.getId() == null) {
            throw new BusinessException("创建学生信息失败");
        }

        log.info("组合创建学生: username={}, userId={}, studentId={}",
                newUser.getUsername(), newUser.getId(), student.getId());
        return student;
    }
}
