package com.company.training.modules.student.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.order.entity.StudentOrderDetail;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.service.CourseService;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.common.web.Result;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.student.service.StudentService;
import com.company.training.common.security.AuthUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 提供学生档案、购课与班级接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AuthUtil authUtil;

    // Endpoint for ClassStudentManage.vue
    @GetMapping("/all-active")
    public Result<List<StudentVO>> getAllActiveStudents(HttpServletRequest request) {
        User user = authUtil.currentUser(request);
        List<StudentVO> students = studentService.getAllActiveStudents();
        // 学生端只需要 id/姓名做展示映射，避免把手机号、邮箱、积分等资料暴露给其他学生
        if ((user.getRole() == null || user.getRole() != 0) && !authUtil.isAdmin(user)) {
            students.forEach(student -> {
                student.setUserId(null);
                student.setUsername(null);
                student.setDepartment(null);
                student.setPhone(null);
                student.setEmail(null);
                student.setStuScore(null);
            });
        }
        return Result.success(students);
    }

    @GetMapping("/list")
    public Result<PageInfo<StudentVO>> getStudentList(StudentQueryVO queryVO,
                                                      HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(studentService.getStudentList(queryVO));
    }

    @PostMapping
    public Result<Boolean> saveStudent(@RequestBody Student student, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        boolean success = studentService.saveStudent(student);
        return success ? Result.success(true) : Result.error("保存学生失败");
    }

    @PutMapping
    public Result<Boolean> updateStudent(@RequestBody Student student, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        boolean success = studentService.updateStudent(student);
        return success ? Result.success(true) : Result.error("更新学生失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStudent(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        boolean success = studentService.deleteStudent(id);
        return success ? Result.success(true) : Result.error("删除学生失败");
    }

    @GetMapping("/{id}")
    public Result<StudentVO> getStudentById(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(studentService.getStudentById(id));
    }

    /**
     * 学生本人更新个人资料（Header: 学生 token）
     */
    @PutMapping("/profile")
    public Result<StudentVO> updateStudentProfile(@Valid @RequestBody StudentProfileDTO profileDTO,
                                                  HttpServletRequest request) {
        authUtil.requireStudent(request);
        Long userId = authUtil.currentUserId(request);
        return Result.success(studentService.updateStudentProfile(userId, profileDTO));
    }

    @PostMapping("/with-user")
    public Result<Student> saveStudentWithUser(@Valid @RequestBody StudentUserDTO studentUserDTO,
                                               HttpServletRequest request) {
        authUtil.requireTeacher(request);
        return Result.success(studentService.saveStudentWithUser(studentUserDTO));
    }

    // 检查课程购买状态
    @GetMapping("/course/purchased/{courseId}")
    public Result<Map<String, Object>> checkCoursePurchased(@PathVariable Long courseId,
                                                            HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        boolean purchased = studentService.checkCoursePurchased(stuId, courseId);
        return Result.success(Map.of("purchased", purchased));
    }

    // 购买课程：价格/名称/教师全部以数据库为准，忽略客户端传入值
    @PostMapping("/course/purchase")
    public Result<Map<String, Object>> purchaseCourse(@RequestBody Map<String, Object> requestData,
                                                      HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        Object courseIdObj = requestData.get("courseId");
        if (courseIdObj == null) {
            throw new BusinessException(400, "缺少课程ID");
        }
        Long courseId = Long.valueOf(courseIdObj.toString());
        Course course = courseService.getCourseById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (course.getStatus() != null && course.getStatus() != 1) {
            throw new BusinessException(400, "课程未上架，无法购买");
        }
        long coursePrice = course.getCouPrice() != null ? course.getCouPrice().longValue() : 0L;
        String teacherName = course instanceof CourseVO vo ? vo.getTeaName() : null;
        String coursePic = course.getCouPic() != null ? course.getCouPic() : "";

        boolean success = studentService.purchaseCourse(stuId, courseId, coursePrice,
                course.getCouName(), teacherName, coursePic);
        if (!success) {
            throw new BusinessException(400, "购买失败，可能已经购买过该课程或积分不足");
        }
        return Result.success(Map.of("message", "购买成功", "success", true));
    }

    // 获取购买的课程列表
    @GetMapping("/courses")
    public Result<Map<String, Object>> getPurchasedCourses(HttpServletRequest request) {
        Long stuId = authUtil.currentStudentId(request);
        List<StudentOrderDetail> purchasedCourses = studentService.getPurchasedCourses(stuId);
        return Result.success(Map.of("data", purchasedCourses, "total", purchasedCourses.size()));
    }
    
    /**
     * 获取学生的班级列表
     */
    @GetMapping("/student-class/student/{stuId}")
    public Result<List<TrainingClass>> getStudentClasses(@PathVariable Long stuId,
                                                         HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(studentService.getClassesByStudentId(stuId));
    }

    /**
     * 获取学生班级的课程列表
     */
    @GetMapping("/student-class/courses/{stuId}")
    public Result<List<ClassCourseVO>> getStudentClassCourses(@PathVariable Long stuId,
                                                              HttpServletRequest request) {
        authUtil.requireSelfOrTeacher(request, stuId);
        return Result.success(studentService.getClassCoursesByStudentId(stuId));
    }
}
