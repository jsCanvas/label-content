package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.User;
import com.creator.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    public PageResult<User> findAll(String keyword, Integer role, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return PageResult.of(
            userMapper.findAll(keyword, role, offset, size),
            userMapper.countAll(keyword, role),
            page, size
        );
    }
    
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        return user;
    }
    
    @Transactional
    public User register(User user) {
        User exists = userMapper.findByUsername(user.getUsername());
        if (exists != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setRole(0);
        user.setStatus(1);
        user.setBalance(BigDecimal.ZERO);
        userMapper.insert(user);
        return user;
    }
    
    @Transactional
    public void update(User user) {
        userMapper.update(user);
    }
    
    @Transactional
    public void updateBalance(Long id, BigDecimal amount) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getBalance().add(amount).compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("余额不足");
        }
        userMapper.updateBalance(id, amount);
    }
    
    @Transactional
    public void delete(Long id) {
        userMapper.delete(id);
    }
}
