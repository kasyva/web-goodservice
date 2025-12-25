package com.example.backend.service;

import com.example.backend.entity.User;
import com.example.backend.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public boolean validatePassword(String inputPassword, String storedPassword) {
        return inputPassword != null && inputPassword.equals(storedPassword);
    }

    public boolean isAdmin(String userType) {
        return "管理员".equals(userType) || "系统管理员".equals(userType) || "ADMIN".equals(userType);
    }

    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        Pattern digitPattern = Pattern.compile(".*\\d.*\\d.*");
        if (!digitPattern.matcher(password).matches()) {
            return false;
        }

        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);

        return hasUpper && hasLower;
    }

    public void registerUser(User user) {
        user.setUserType("普通用户");
        userMapper.insert(user);
    }
}
