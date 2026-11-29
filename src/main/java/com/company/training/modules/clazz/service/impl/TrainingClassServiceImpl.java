package com.company.training.modules.clazz.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.modules.clazz.entity.StudentClass;
import com.company.training.modules.clazz.entity.CourseClass;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.order.entity.StudentOrder;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.clazz.vo.ClassQueryVO;
import com.company.training.modules.clazz.mapper.TrainingClassMapper;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.clazz.mapper.CourseClassMapper;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.course.mapper.CourseMapper;
import com.company.training.modules.order.mapper.StudentOrderMapper;
import com.company.training.modules.clazz.service.TrainingClassService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.training.modules.course.vo.CourseVO;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
public class TrainingClassServiceImpl implements TrainingClassService {

    @Autowired
    private TrainingClassMapper trainingClassMapper;

    @Autowired
    private StudentClassMapper studentClassMapper;

    @Autowired
    private CourseClassMapper courseClassMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private StudentOrderMapper studentOrderMapper;

    @Autowired
    private AuthUtil authUtil;

    // == Class Info Management ==
    @Override
    @Transactional
    public boolean saveClass(TrainingClass trainingClass) {
        authUtil.requireTeacher();
        trainingClass.setClassStuNum(0); // Initialize student count
        boolean success = trainingClassMapper.insert(trainingClass) > 0;
        log.info("新增班级: id={}, name={}", trainingClass.getId(), trainingClass.getClassName());
        return success;
    }

    @Override
    @Transactional
    public boolean updateClass(TrainingClass trainingClass) {
        authUtil.requireClassTeacher(trainingClass.getId());
        // Student count should ideally be updated via add/remove student methods
        boolean success = trainingClassMapper.updateByPrimaryKey(trainingClass) > 0;
        log.info("更新班级: id={}, name={}", trainingClass.getId(), trainingClass.getClassName());
        return success;
    }

    @Override
    @Transactional
    public boolean deleteClass(Long id) {
        authUtil.requireClassTeacher(id);
        // Optionally, also remove associations in student_class and course_class
         studentClassMapper.deleteByClassId(id);
         courseClassMapper.deleteByClassId(id);
        boolean success = trainingClassMapper.logicalDeleteByPrimaryKey(id) > 0;
        log.info("删除班级: id={}, success={}", id, success);
        return success;
    }

    @Override
    public TrainingClass getClassById(Long id) {
        return trainingClassMapper.selectByPrimaryKey(id);
    }

    @Override
    public TrainingClass getClassByIdForCurrentUser(Long id) {
        authUtil.requireTeacher();
        return getClassById(id);
    }

    @Override
    public PageInfo<TrainingClass> getClassList(ClassQueryVO queryVO) {
        authUtil.requireTeacher();
        PageHelper.startPage(queryVO.getPageNum(), queryVO.getPageSize());
        List<TrainingClass> list = trainingClassMapper.selectByCondition(queryVO);
        return new PageInfo<>(list);
    }

    @Override
    public List<TrainingClass> getAllClasses() {
        authUtil.requireTeacher();
        return trainingClassMapper.selectAll();
    }


    // == Class Student Management ==
    @Override
    public List<StudentVO> getStudentsByClassId(Long classId) {
        authUtil.requireTeacher();
        return studentClassMapper.findStudentsByClassId(classId);
    }

    @Override
    public List<StudentVO> getAvailableStudentsForClass(Long classId) {
        authUtil.requireTeacher();
        List<StudentVO> allStudents = studentMapper.selectAllActiveStudentVOs();
        List<StudentVO> studentsInClass = studentClassMapper.findStudentsByClassId(classId);
        List<Long> studentIdsInClass = studentsInClass.stream().map(Student::getId).collect(Collectors.toList());
        return allStudents.stream()
                .filter(student -> !studentIdsInClass.contains(student.getId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public int addStudentsToClass(Long classId, List<Long> stuIds) {
        authUtil.requireClassTeacher(classId);
        if (stuIds == null || stuIds.isEmpty()) {
            throw new BusinessException(400, "studentIds 不能为空");
        }
        List<Long> distinctIds = stuIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (distinctIds.isEmpty()) {
            throw new BusinessException(400, "studentIds 不能为空");
        }
        if (trainingClassMapper.selectByPrimaryKey(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }
        int inserted = studentClassMapper.batchInsert(classId, distinctIds);
        if (inserted > 0) {
            trainingClassMapper.updateStudentCount(classId, inserted);
        }
        log.info("批量加入班级: classId={}, requestCount={}, inserted={}",
                classId, distinctIds.size(), inserted);
        return inserted;
    }

    @Override
    @Transactional
    public boolean addStudentToClass(Long classId, Long studentId) {
        authUtil.requireClassTeacher(classId);
        try {
            // 1. 添加学生到班级
            StudentClass sc = new StudentClass();
            sc.setClassId(classId);
            sc.setStuId(studentId);
            int inserted = studentClassMapper.insert(sc);
            if (inserted <= 0) {
                return false;
            }
            
            // 2. 更新班级学生数量
            trainingClassMapper.updateStudentCount(classId, 1);
            
            // 3. 获取班级中的所有课程
            List<CourseVO> courses = courseClassMapper.getCoursesByClassId(classId);
            
            // 4. 为该学生创建所有班级课程的购买记录
            for (CourseVO courseVO : courses) {
                Long courseId = courseVO.getId();
                
                // 检查学生是否已经购买了该课程
                StudentOrderDetail existingOrder = studentOrderMapper.selectOrderDetailByStuIdAndCourseId(studentId, courseId);
                if (existingOrder != null) {
                    continue; // 已经购买过，跳过
                }
                
                // 获取完整的课程信息
                Course course = courseMapper.selectByPrimaryKey(courseId);
                if (course == null) {
                    continue;
                }
                
                // 创建订单
                StudentOrder order = new StudentOrder();
                order.setCode("CLASS_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
                order.setStuId(studentId);
                order.setAmount(course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L);
                order.setCreateTime(LocalDateTime.now());
                order.setUpdateTime(LocalDateTime.now());
                order.setDeleted(0);
                
                int orderResult = studentOrderMapper.insert(order);
                if (orderResult <= 0) {
                    continue; // 订单创建失败，跳过该课程
                }
                
                // 创建订单详情
                StudentOrderDetail orderDetail = new StudentOrderDetail();
                orderDetail.setOrderId(order.getId());
                orderDetail.setCouId(courseId);
                orderDetail.setCouPrice(course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L);
                orderDetail.setCouPic(course.getCouPic());
                orderDetail.setTeaName("教师"); // 可以根据需要获取教师姓名
                orderDetail.setCouName(course.getCouName());
                orderDetail.setCreateTime(LocalDateTime.now());
                orderDetail.setUpdateTime(LocalDateTime.now());
                orderDetail.setDeleted(0);
                
                studentOrderMapper.insertOrderDetail(orderDetail);
            }
            
            log.info("加入班级: classId={}, studentId={}", classId, studentId);
            return true;
        } catch (Exception e) {
            log.error("添加学生到班级失败: classId={}, studentId={}", classId, studentId, e);
            throw new RuntimeException("添加学生到班级失败", e);
        }
    }

    @Override
    @Transactional
    public boolean removeStudentFromClass(Long classId, Long studentId) {
        authUtil.requireClassTeacher(classId);
        int deleted = studentClassMapper.delete(classId, studentId);
        if (deleted > 0) {
            trainingClassMapper.updateStudentCount(classId, -1);
            log.info("移出班级: classId={}, studentId={}", classId, studentId);
            return true;
        }
        return false;
    }

    // == Class Course Management ==
    @Override
    public List<CourseVO> getCoursesByClassId(Long classId) {
        authUtil.requireTeacher();
        List<CourseVO> courses = courseClassMapper.getCoursesByClassId(classId);
        log.debug("查询班级课程: classId={}, count={}", classId, courses == null ? 0 : courses.size());
        return courses;
    }

    @Override
    public List<CourseVO> getAvailableCoursesForClass(Long classId) {
        authUtil.requireTeacher();
        return courseClassMapper.getAvailableCoursesForClass(classId);
    }

    @Override
    @Transactional
    public boolean addCourseToClass(Long classId, Long courseId) {
        authUtil.requireClassTeacher(classId);
        try {
            // 1. 添加课程到班级
            CourseClass cc = new CourseClass();
            cc.setClassId(classId);
            cc.setCouId(courseId);
            int result = courseClassMapper.insert(cc);
            if (result <= 0) {
                return false;
            }
            
            // 2. 获取课程信息
            Course course = courseMapper.selectByPrimaryKey(courseId);
            if (course == null) {
                return false;
            }
            
            // 3. 获取班级中的所有学生
            List<StudentVO> students = studentClassMapper.findStudentsByClassId(classId);
            
            // 4. 为每个学生创建购买记录
            for (Student student : students) {
                // 检查学生是否已经购买了该课程
                StudentOrderDetail existingOrder = studentOrderMapper.selectOrderDetailByStuIdAndCourseId(student.getId(), courseId);
                if (existingOrder != null) {
                    continue; // 已经购买过，跳过
                }
                
                // 创建订单
                StudentOrder order = new StudentOrder();
                order.setCode("CLASS_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
                order.setStuId(student.getId());
                order.setAmount(course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L);
                order.setCreateTime(LocalDateTime.now());
                order.setUpdateTime(LocalDateTime.now());
                order.setDeleted(0);
                
                int orderResult = studentOrderMapper.insert(order);
                if (orderResult <= 0) {
                    continue; // 订单创建失败，跳过该学生
                }
                
                // 创建订单详情
                StudentOrderDetail orderDetail = new StudentOrderDetail();
                orderDetail.setOrderId(order.getId());
                orderDetail.setCouId(courseId);
                orderDetail.setCouPrice(course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L);
                orderDetail.setCouPic(course.getCouPic());
                orderDetail.setTeaName("教师"); // 可以根据需要获取教师姓名
                orderDetail.setCouName(course.getCouName());
                orderDetail.setCreateTime(LocalDateTime.now());
                orderDetail.setUpdateTime(LocalDateTime.now());
                orderDetail.setDeleted(0);
                
                studentOrderMapper.insertOrderDetail(orderDetail);
            }
            
            log.info("班级分配课程: classId={}, courseId={}", classId, courseId);
            return true;
        } catch (Exception e) {
            log.error("添加课程到班级失败: classId={}, courseId={}", classId, courseId, e);
            throw new RuntimeException("添加课程到班级失败", e);
        }
    }

    @Override
    @Transactional
    public boolean removeCourseFromClass(Long classId, Long courseId) {
        authUtil.requireClassTeacher(classId);
        boolean success = courseClassMapper.deleteByClassIdAndCourseId(classId, courseId) > 0;
        log.info("移除班级课程: classId={}, courseId={}, success={}", classId, courseId, success);
        return success;
    }
}
