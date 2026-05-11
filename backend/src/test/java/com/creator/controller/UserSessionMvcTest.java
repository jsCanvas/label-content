package com.creator.controller;

import com.creator.config.GlobalExceptionHandler;
import com.creator.entity.User;
import com.creator.service.UserService;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserSessionMvcTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .addInterceptors(new AuthInterceptor(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void loginShouldStoreSanitizedUserInSession() throws Exception {
        User loginUser = new User();
        loginUser.setId(1L);
        loginUser.setUsername("admin");
        loginUser.setPassword("123456");
        loginUser.setRole(2);
        loginUser.setStatus(1);

        User requestBody = new User();
        requestBody.setUsername("admin");
        requestBody.setPassword("123456");

        when(userService.login(eq("admin"), eq("123456"))).thenReturn(loginUser);

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(request().sessionAttribute(AuthContext.SESSION_USER, loginUser));
    }

    @Test
    void meShouldReturnUnauthorizedWhenNoSession() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void meShouldReturnCurrentUserFromSession() throws Exception {
        User sessionUser = new User();
        sessionUser.setId(2L);
        sessionUser.setUsername("creator1");
        sessionUser.setRole(1);
        sessionUser.setStatus(1);

        User currentUser = new User();
        currentUser.setId(2L);
        currentUser.setUsername("creator1");
        currentUser.setNickname("创作者");
        currentUser.setRole(1);
        currentUser.setStatus(1);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthContext.SESSION_USER, sessionUser);

        when(userService.findById(2L)).thenReturn(currentUser);

        mockMvc.perform(get("/api/users/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.nickname").value("创作者"));
    }
}
