package com.creator.support.auth;

import com.creator.entity.User;

public final class AuthHelper {

    private AuthHelper() {
    }

    public static User requireLogin() {
        User user = AuthContext.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("请先登录");
        }
        return user;
    }

    public static User requireAdmin() {
        User user = requireLogin();
        if (!isAdmin(user)) {
            throw new ForbiddenException("无权限访问");
        }
        return user;
    }

    public static User requireCreator() {
        User user = requireLogin();
        if (user.getRole() == null || user.getRole() < 1) {
            throw new ForbiddenException("仅创作者可操作");
        }
        return user;
    }

    public static void requireSelfOrAdmin(Long userId) {
        User user = requireLogin();
        if (!isAdmin(user) && !user.getId().equals(userId)) {
            throw new ForbiddenException("无权限访问");
        }
    }

    public static boolean isAdmin(User user) {
        return user != null && user.getRole() != null && user.getRole() == 2;
    }
}
