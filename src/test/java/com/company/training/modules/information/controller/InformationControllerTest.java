package com.company.training.modules.information.controller;

import com.company.training.modules.information.entity.InformationComments;
import com.company.training.modules.information.service.InformationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InformationControllerTest {

    @Mock
    private InformationService informationService;

    @InjectMocks
    private InformationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void createCommentUsesCurrentUser() throws Exception {
        when(informationService.createCommentForCurrentUser(eq(19001L), any(InformationComments.class)))
                .thenAnswer(invocation -> invocation.getArgument(1));

        mockMvc.perform(post("/api/information/19001/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":9999,\"content\":\"hello\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<InformationComments> captor = ArgumentCaptor.forClass(InformationComments.class);
        verify(informationService).createCommentForCurrentUser(eq(19001L), captor.capture());
        assertEquals("hello", captor.getValue().getContent());
    }
}
