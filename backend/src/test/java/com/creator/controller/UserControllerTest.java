package com.creator.controller;

import com.creator.common.Result;
import com.creator.entity.User;
import com.creator.service.UserService;
import com.creator.support.auth.AuthContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void updateShouldRejectDisablingAdminUsers() {
        User operator = new User();
        operator.setId(99L);
        operator.setRole(2);
        operator.setStatus(1);
        AuthContext.setCurrentUser(operator);

        User existing = new User();
        existing.setId(1L);
        existing.setRole(2);
        existing.setStatus(1);

        User payload = new User();
        payload.setStatus(0);

        when(userService.findById(1L)).thenReturn(existing);

        Result<Void> result = userController.update(1L, payload);

        assertEquals(500, result.getCode());
        assertEquals("管理员账号不允许禁用", result.getMessage());
        assertNull(result.getData());
        verify(userService, never()).update(payload);
        AuthContext.clear();
    }
}
