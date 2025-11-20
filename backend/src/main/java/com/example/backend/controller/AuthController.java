package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.mapper.UserMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserMapper userMapper;

    public AuthController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        User user = userMapper.findByUsername(username);
        
        Map<String, Object> response = new HashMap<>();
        
        if (user == null || !user.getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "用户名或密码错误");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("message", "登录成功");
        response.put("data", user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> registerData) {
        String username = registerData.get("username");
        String password = registerData.get("password");
        String realName = registerData.get("realName");
        String phone = registerData.get("phone");
        String userProfile = registerData.get("userProfile");

        Map<String, Object> response = new HashMap<>();

        // 检查用户名是否已存在
        if (userMapper.findByUsername(username) != null) {
            response.put("success", false);
            response.put("message", "用户名已存在");
            return ResponseEntity.ok(response);
        }

        // 验证密码强度
        if (!isValidPassword(password)) {
            response.put("success", false);
            response.put("message", "密码不符合要求：至少6位，包含至少两个数字，不能全大写或全小写");
            return ResponseEntity.ok(response);
        }

        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setUserType("普通用户");
            user.setRealName(realName);
            user.setPhone(phone);
            user.setUserProfile(userProfile);

            userMapper.insert(user);

            response.put("success", true);
            response.put("message", "注册成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "注册失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        // 检查是否包含至少两个数字
        Pattern digitPattern = Pattern.compile(".*\\d.*\\d.*");
        if (!digitPattern.matcher(password).matches()) {
            return false;
        }

        // 检查是否全大写或全小写
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        
        return hasUpper && hasLower;
    }
}


