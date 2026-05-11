package com.creator.controller;

import com.creator.config.GlobalExceptionHandler;
import com.creator.entity.User;
import com.creator.service.CommentService;
import com.creator.service.CreatorService;
import com.creator.service.PurchaseService;
import com.creator.service.TipService;
import com.creator.service.UserService;
import com.creator.service.WorkService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ValidationMvcTest {

    @Mock
    private UserService userService;

    @Mock
    private CreatorService creatorService;

    @Mock
    private WorkService workService;

    @Mock
    private PurchaseService purchaseService;

    @Mock
    private TipService tipService;

    @Mock
    private CommentService commentService;

    @InjectMocks
    private WorkController workController;

    @InjectMocks
    private PurchaseController purchaseController;

    @InjectMocks
    private TipController tipController;

    @InjectMocks
    private CommentController commentController;

    @InjectMocks
    private CreatorController creatorController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                        workController,
                        purchaseController,
                        tipController,
                        commentController,
                        creatorController)
                .addInterceptors(new AuthInterceptor(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createPaidWorkShouldRejectNonPositivePrice() throws Exception {
        MockHttpSession session = createSessionUser(1L, 1);

        Map<String, Object> body = new HashMap<>();
        body.put("title", "付费作品");
        body.put("content", "内容");
        body.put("isPaid", 1);
        body.put("price", BigDecimal.ZERO);

        mockMvc.perform(post("/api/works")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(workService);
    }

    @Test
    void purchaseShouldRejectMissingWorkId() throws Exception {
        MockHttpSession session = createSessionUser(2L, 0);

        mockMvc.perform(post("/api/purchases")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(purchaseService);
    }

    @Test
    void tipShouldRejectNonPositiveAmount() throws Exception {
        MockHttpSession session = createSessionUser(3L, 0);

        Map<String, Object> body = new HashMap<>();
        body.put("creatorId", 9L);
        body.put("amount", BigDecimal.ZERO);

        mockMvc.perform(post("/api/tips")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(tipService);
    }

    @Test
    void commentShouldRejectBlankContent() throws Exception {
        MockHttpSession session = createSessionUser(4L, 0);

        Map<String, Object> body = new HashMap<>();
        body.put("workId", 5L);
        body.put("content", "   ");

        mockMvc.perform(post("/api/comments")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(commentService);
    }

    @Test
    void rejectCreatorShouldRequireReason() throws Exception {
        MockHttpSession session = createSessionUser(5L, 2);

        Map<String, Object> body = new HashMap<>();
        body.put("reason", " ");

        mockMvc.perform(post("/api/creators/99/reject")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    private MockHttpSession createSessionUser(Long userId, Integer role) {
        User sessionUser = new User();
        sessionUser.setId(userId);
        sessionUser.setRole(role);
        sessionUser.setStatus(1);

        when(userService.findById(userId)).thenReturn(sessionUser);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthContext.SESSION_USER, sessionUser);
        return session;
    }
}
