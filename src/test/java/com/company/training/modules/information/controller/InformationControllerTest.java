package com.company.training.modules.information.controller;

import com.company.training.common.security.AuthUtil;
import com.company.training.modules.auth.entity.User;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InformationControllerTest {

    @Mock
    private InformationService informationService;
    @Mock
    private AuthUtil authUtil;

    @InjectMocks
    private InformationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void createCommentIgnoresBodyUserId() throws Exception {
        User user = new User();
        user.setId(2001L);
        user.setRole(1);
        user.setUsername("student1");
        when(authUtil.currentUser(any())).thenReturn(user);
        when(informationService.createComment(any())).thenAnswer(invocation -> {
            InformationComments comment = invocation.getArgument(0);
            comment.setId(1L);
            return comment;
        });

        mockMvc.perform(post("/api/information/19001/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":9999,\"content\":\"hello\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<InformationComments> captor = ArgumentCaptor.forClass(InformationComments.class);
        verify(informationService).createComment(captor.capture());
        assertEquals(2001L, captor.getValue().getUserId());
        assertEquals(19001L, captor.getValue().getInfoId());
    }
}
