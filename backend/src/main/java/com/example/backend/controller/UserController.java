package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.mapper.UserMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        User user = userMapper.findById(id);
        
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("data", user);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Integer id, @RequestBody Map<String, String> updateData) {
        Map<String, Object> response = new HashMap<>();

        User user = userMapper.findById(id);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.ok(response);
        }

        String realName = updateData.get("realName");
        String phone = updateData.get("phone");
        String userProfile = updateData.get("userProfile");
        String password = updateData.get("password");

        if (realName != null) user.setRealName(realName);
        if (phone != null) user.setPhone(phone);
        if (userProfile != null) user.setUserProfile(userProfile);
        if (password != null && !password.isEmpty()) {
            // 验证密码强度
            if (password.length() < 6 || !password.matches(".*\\d.*\\d.*")) {
                response.put("success", false);
                response.put("message", "密码不符合要求：至少6位，包含至少两个数字，不能全大写或全小写");
                return ResponseEntity.ok(response);
            }
            user.setPassword(password);
        }

        userMapper.update(user);
        response.put("success", true);
        response.put("message", "更新成功");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admins")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        List<User> users = userMapper.findByType("普通用户");
        response.put("success", true);
        response.put("data", users);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/verify-password")
    public ResponseEntity<Map<String, Object>> verifyPassword(@PathVariable Integer id, @RequestBody Map<String, String> data) {
        Map<String, Object> response = new HashMap<>();
        
        User user = userMapper.findById(id);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户不存在");
            return ResponseEntity.ok(response);
        }

        String oldPassword = data.get("oldPassword");
        if (oldPassword == null || !oldPassword.equals(user.getPassword())) {
            response.put("success", false);
            response.put("message", "旧密码不正确");
            return ResponseEntity.ok(response);
        }

        response.put("success", true);
        response.put("message", "密码验证成功");
        return ResponseEntity.ok(response);
    }
}
