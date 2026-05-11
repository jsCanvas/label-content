package com.creator.controller;

import com.creator.config.GlobalExceptionHandler;
import com.creator.entity.User;
import com.creator.entity.Work;
import com.creator.mapper.CreatorMapper;
import com.creator.mapper.FollowMapper;
import com.creator.mapper.WorkMapper;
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

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ControllerAuthorizationMvcTest {

    @Mock
    private UserService userService;

    @Mock
    private WorkService workService;

    @Mock
    private PurchaseService purchaseService;

    @Mock
    private CreatorMapper creatorMapper;

    @Mock
    private WorkMapper workMapper;

    @Mock
    private FollowMapper followMapper;

    @Mock
    private TipService tipService;

    @InjectMocks
    private WorkController workController;

    @InjectMocks
    private PurchaseController purchaseController;

    @InjectMocks
    private DashboardController dashboardController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(workController, purchaseController, dashboardController)
                .addInterceptors(new AuthInterceptor(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createWorkShouldRequireCreatorRole() throws Exception {
        MockHttpSession session = createSessionUser(10L, 0);
        Work work = new Work();
        work.setTitle("测试作品");
        work.setContent("测试内容");
        work.setIsPaid(0);
        work.setPrice(java.math.BigDecimal.ZERO);

        mockMvc.perform(post("/api/works")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(work)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        verifyNoInteractions(workService);
    }

    @Test
    void adminDashboardShouldRequireAdminRole() throws Exception {
        MockHttpSession session = createSessionUser(20L, 1);

        mockMvc.perform(get("/api/dashboard/admin").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        verifyNoInteractions(creatorMapper, workMapper, followMapper, tipService, purchaseService);
    }

    @Test
    void purchaseShouldUseCurrentUserInsteadOfRequestBodyUserId() throws Exception {
        MockHttpSession session = createSessionUser(30L, 0);
        Map<String, Long> body = new HashMap<>();
        body.put("userId", 999L);
        body.put("workId", 55L);

        mockMvc.perform(post("/api/purchases")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(purchaseService).purchase(30L, 55L);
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
