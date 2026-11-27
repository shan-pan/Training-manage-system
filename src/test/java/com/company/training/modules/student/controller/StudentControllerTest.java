package com.company.training.modules.student.controller;

import com.company.training.common.security.AuthUtil;
import com.company.training.modules.course.service.CourseService;
import com.company.training.modules.course.vo.CourseVO;
import com.company.training.modules.student.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;
    @Mock
    private CourseService courseService;
    @Mock
    private AuthUtil authUtil;

    @InjectMocks
    private StudentController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void purchaseUsesDatabasePriceInsteadOfRequestBody() throws Exception {
        when(authUtil.currentStudentId(any())).thenReturn(400L);

        CourseVO course = new CourseVO();
        course.setId(6001L);
        course.setTeaId(3001L);
        course.setCouName("SpringBoot实战");
        course.setCouPrice(BigDecimal.valueOf(49));
        course.setCouPic("/uploads/img/cover.png");
        course.setStatus(1);
        course.setTeaName("陈海涛");
        when(courseService.getCourseById(6001L)).thenReturn(course);
        when(studentService.purchaseCourse(eq(400L), eq(6001L), eq(49L),
                eq("SpringBoot实战"), eq("陈海涛"), eq("/uploads/img/cover.png")))
                .thenReturn(true);

        mockMvc.perform(post("/api/student/course/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":6001,\"coursePrice\":0,\"courseName\":\"伪造课程\"}"))
                .andExpect(status().isOk());

        verify(studentService).purchaseCourse(400L, 6001L, 49L,
                "SpringBoot实战", "陈海涛", "/uploads/img/cover.png");
    }
}
