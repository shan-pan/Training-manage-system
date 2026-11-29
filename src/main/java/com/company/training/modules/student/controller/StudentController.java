package com.company.training.modules.student.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import com.company.training.modules.order.service.StudentOrderService;
import com.company.training.modules.student.dto.CoursePurchaseDTO;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.student.vo.CoursePurchasedVO;
import com.company.training.modules.student.vo.PurchaseResultVO;
import com.company.training.modules.student.vo.PurchasedCourseListVO;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import com.github.pagehelper.PageInfo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供学生档案、购课与班级接口。
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentOrderService orderService;

    // Endpoint for ClassStudentManage.vue
    @GetMapping("/all-active")
    public Result<List<StudentVO>> getAllActiveStudents() {
        return Result.success(studentService.getAllActiveStudentsForCurrentUser());
    }

    @GetMapping("/list")
    public Result<PageInfo<StudentVO>> getStudentList(StudentQueryVO queryVO) {
        return Result.success(studentService.getStudentList(queryVO));
    }

    @PostMapping
    public Result<Boolean> saveStudent(@RequestBody Student student) {
        return Result.success(studentService.saveStudent(student));
    }

    @PutMapping
    public Result<Boolean> updateStudent(@RequestBody Student student) {
        return Result.success(studentService.updateStudent(student));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStudent(@PathVariable Long id) {
        return Result.success(studentService.deleteStudent(id));
    }

    @GetMapping("/{id}")
    public Result<StudentVO> getStudentById(@PathVariable Long id) {
        return Result.success(studentService.getStudentByIdForCurrentUser(id));
    }

    /** 学生本人更新个人资料（Header: 学生 token） */
    @PutMapping("/profile")
    public Result<StudentVO> updateStudentProfile(@Valid @RequestBody StudentProfileDTO profileDTO) {
        return Result.success(studentService.updateStudentProfileForCurrentStudent(profileDTO));
    }

    @PostMapping("/with-user")
    public Result<Student> saveStudentWithUser(@Valid @RequestBody StudentUserDTO studentUserDTO) {
        return Result.success(studentService.saveStudentWithUser(studentUserDTO));
    }

    // 检查课程购买状态
    @GetMapping("/course/purchased/{courseId}")
    public Result<CoursePurchasedVO> checkCoursePurchased(@PathVariable Long courseId) {
        return Result.success(orderService.checkCoursePurchasedForCurrentStudent(courseId));
    }

    // 购买课程：价格/名称/教师全部以数据库为准，忽略客户端传入值
    @PostMapping("/course/purchase")
    public Result<PurchaseResultVO> purchaseCourse(@Valid @RequestBody CoursePurchaseDTO dto) {
        return Result.success(orderService.purchaseCourseForCurrentStudent(dto.getCourseId()));
    }

    // 获取购买的课程列表
    @GetMapping("/courses")
    public Result<PurchasedCourseListVO> getPurchasedCourses() {
        return Result.success(orderService.getPurchasedCoursesForCurrentStudent());
    }

    /** 获取学生的班级列表 */
    @GetMapping("/student-class/student/{stuId}")
    public Result<List<TrainingClass>> getStudentClasses(@PathVariable Long stuId) {
        return Result.success(studentService.getClassesByStudentId(stuId));
    }

    /** 获取学生班级的课程列表 */
    @GetMapping("/student-class/courses/{stuId}")
    public Result<List<ClassCourseVO>> getStudentClassCourses(@PathVariable Long stuId) {
        return Result.success(studentService.getClassCoursesByStudentId(stuId));
    }
}
