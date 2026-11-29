package com.company.training.modules.student.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.modules.learning.dto.CheckinResultDTO;
import com.company.training.modules.learning.service.CheckinService;
import com.company.training.modules.student.dto.StudentProfileDTO;
import com.company.training.modules.student.dto.StudentUserDTO;
import com.company.training.modules.auth.entity.User;
import com.company.training.modules.student.entity.Student;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.vo.ClassCourseVO;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.student.vo.StudentQueryVO;
import com.company.training.modules.student.vo.StudentVO;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.student.mapper.StudentMapper;
import com.company.training.modules.clazz.mapper.StudentClassMapper;
import com.company.training.modules.auth.mapper.UserMapper;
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

@Slf4j
@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;
    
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
    private AuthUtil authUtil;

    @Override
    public List<StudentVO> getAllActiveStudents() {
        return studentMapper.selectAllActiveStudentVOs();
    }

    @Override
    public List<StudentVO> getAllActiveStudentsForCurrentUser() {
        User user = authUtil.currentUser();
        List<StudentVO> students = getAllActiveStudents();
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
        return students;
    }

    @Override
    public PageInfo<StudentVO> getStudentList(StudentQueryVO queryVO) {
        authUtil.requireTeacher();
        PageHelper.startPage(queryVO.getPageNum(), queryVO.getPageSize());
        List<StudentVO> list = studentMapper.selectVOByCondition(queryVO);
        // 打卡记录以签到服务为事实来源，按本周实时计算
        LocalDate today = LocalDate.now();
        list.forEach(student -> student.setClock(checkinService.weekClock(student.getId(), today)));
        return new PageInfo<>(list);
    }

    @Override
    public boolean saveStudent(Student student) {
        authUtil.requireTeacher();
        return studentMapper.insert(student) > 0;
    }

    @Override
    public boolean updateStudent(Student student) {
        authUtil.requireTeacher();
        return studentMapper.updateByPrimaryKey(student) > 0;
    }

    @Override
    public boolean deleteStudent(Long id) {
        authUtil.requireTeacher();
        return studentMapper.logicalDeleteByPrimaryKey(id) > 0;
    }

    @Override
    public StudentVO getStudentByIdForCurrentUser(Long id) {
        authUtil.requireTeacher();
        return getStudentById(id);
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
    public StudentVO getStudentProfileForCurrentUser() {
        return getStudentProfile(authUtil.currentUserId());
    }

    @Override
    public StudentVO updateStudentProfileForCurrentStudent(StudentProfileDTO profileDTO) {
        return updateStudentProfile(authUtil.currentUserId(), profileDTO);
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
        authUtil.requireSelfOrTeacher(studentId);
        try {
            return studentClassMapper.findClassesByStudentId(studentId);
        } catch (Exception e) {
            log.error("查询学生班级失败: studentId={}", studentId, e);
            return List.of();
        }
    }

    @Override
    public List<ClassCourseVO> getClassCoursesByStudentId(Long studentId) {
        authUtil.requireSelfOrTeacher(studentId);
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
        authUtil.requireTeacher();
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
