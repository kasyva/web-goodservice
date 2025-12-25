package com.example.backend.service;

import com.example.backend.entity.User;
import com.example.backend.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User findById(Integer id) {
        return userMapper.findById(id);
    }

    public List<User> findByType(String userType) {
        return userMapper.findByType(userType);
    }

    public void updateUser(User user) {
        userMapper.update(user);
    }

    public boolean verifyPassword(Integer userId, String oldPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        return oldPassword != null && oldPassword.equals(user.getPassword());
    }

    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        return password.matches(".*\\d.*\\d.*");
    }
}
