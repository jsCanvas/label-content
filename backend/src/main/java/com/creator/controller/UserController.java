package com.creator.controller;

import com.creator.common.PageResult;
import com.creator.common.Result;
import com.creator.entity.User;
import com.creator.service.UserService;
import com.creator.support.auth.AuthContext;
import com.creator.support.auth.AuthHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result<User> login(@RequestBody User user, HttpSession session) {
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        loginUser.setPassword(null);
        session.setAttribute(AuthContext.SESSION_USER, loginUser);
        return Result.success(loginUser);
    }

    @GetMapping("/me")
    public Result<User> me() {
        User currentUser = AuthHelper.requireLogin();
        currentUser.setPassword(null);
        return Result.success(currentUser);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return Result.success();
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        User newUser = userService.register(user);
        newUser.setPassword(null);
        return Result.success(newUser);
    }
    
    @GetMapping("/{id:\\d+}")
    public Result<User> getById(@PathVariable Long id) {
        AuthHelper.requireSelfOrAdmin(id);
        User user = userService.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @GetMapping
    public Result<PageResult<User>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        AuthHelper.requireAdmin();
        PageResult<User> result = userService.findAll(keyword, role, page, size);
        result.getList().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }
    
    @PutMapping("/{id:\\d+}")
    public Result<Void> update(@PathVariable Long id, @RequestBody User user) {
        User currentUser = AuthHelper.requireLogin();
        AuthHelper.requireSelfOrAdmin(id);
        User existing = userService.findById(id);
        if (existing == null) {
            return Result.error("用户不存在");
        }
        if (existing.getRole() != null && existing.getRole() == 2
                && user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("管理员账号不允许禁用");
        }
        if (!AuthHelper.isAdmin(currentUser)) {
            user.setRole(null);
            user.setStatus(null);
            user.setBalance(null);
        }
        user.setId(id);
        userService.update(user);
        return Result.success();
    }
    
    @PostMapping("/{id:\\d+}/recharge")
    public Result<Void> recharge(@PathVariable Long id, @RequestBody Map<String, BigDecimal> body) {
        AuthHelper.requireSelfOrAdmin(id);
        BigDecimal amount = body.get("amount");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("充值金额无效");
        }
        userService.updateBalance(id, amount);
        return Result.success();
    }
    
    @DeleteMapping("/{id:\\d+}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthHelper.requireAdmin();
        userService.delete(id);
        return Result.success();
    }
}
