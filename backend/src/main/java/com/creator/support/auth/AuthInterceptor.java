package com.creator.support.auth;

import com.creator.entity.User;
import com.creator.service.UserService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final UserService userService;

    public AuthInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        AuthContext.clear();

        HttpSession session = request.getSession(false);
        if (session == null) {
            return true;
        }

        Object sessionUser = session.getAttribute(AuthContext.SESSION_USER);
        if (!(sessionUser instanceof User)) {
            return true;
        }

        User loginUser = (User) sessionUser;
        if (loginUser.getId() == null) {
            session.removeAttribute(AuthContext.SESSION_USER);
            return true;
        }

        User latestUser = userService.findById(loginUser.getId());
        if (latestUser == null || latestUser.getStatus() == null || latestUser.getStatus() == 0) {
            session.removeAttribute(AuthContext.SESSION_USER);
            return true;
        }

        latestUser.setPassword(null);
        session.setAttribute(AuthContext.SESSION_USER, latestUser);
        AuthContext.setCurrentUser(latestUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
