package com.company.training.modules.student.controller;

import com.company.training.modules.order.service.StudentOrderService;
import com.company.training.modules.student.service.StudentService;
import com.company.training.modules.student.vo.PurchaseResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;
    @Mock
    private StudentOrderService orderService;

    @InjectMocks
    private StudentController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void purchaseUsesCurrentStudentAndDatabasePrice() throws Exception {
        PurchaseResultVO result = new PurchaseResultVO();
        result.setSuccess(true);
        result.setMessage("购买成功");
        when(orderService.purchaseCourseForCurrentStudent(6001L)).thenReturn(result);

        mockMvc.perform(post("/api/student/course/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":6001,\"coursePrice\":0,\"courseName\":\"伪造课程\"}"))
                .andExpect(status().isOk());

        verify(orderService).purchaseCourseForCurrentStudent(6001L);
    }
}
