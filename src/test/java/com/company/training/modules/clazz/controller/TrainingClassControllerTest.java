package com.company.training.modules.clazz.controller;

import com.company.training.common.web.BusinessException;
import com.company.training.common.web.GlobalExceptionHandler;
import com.company.training.modules.clazz.entity.TrainingClass;
import com.company.training.modules.clazz.service.TrainingClassService;
import com.company.training.modules.clazz.service.impl.TeacherClassServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingClassControllerTest {

    @Mock
    private TrainingClassService trainingClassService;
    @Mock
    private TeacherClassServiceImpl teacherClassService;

    @InjectMocks
    private TrainingClassController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createClassRequiresTeacher() throws Exception {
        doThrow(new BusinessException(403, "无权限"))
                .when(trainingClassService).saveClass(any(TrainingClass.class));

        mockMvc.perform(post("/api/class")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"className\":\"测试班\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateClassRequiresClassTeacher() throws Exception {
        doThrow(new BusinessException(403, "只能操作自己负责的班级"))
                .when(trainingClassService).updateClass(any(TrainingClass.class));

        mockMvc.perform(put("/api/class")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":9001,\"className\":\"测试班\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void classStudentListRequiresTeacher() throws Exception {
        doThrow(new BusinessException(403, "无权限"))
                .when(trainingClassService).getStudentsByClassId(eq(9001L));

        mockMvc.perform(get("/api/class/9001/students"))
                .andExpect(status().isForbidden());
    }
}
