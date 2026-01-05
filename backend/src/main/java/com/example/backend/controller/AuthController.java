package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String loginType = loginData.get("type");

        Map<String, Object> response = new HashMap<>();

        //查询用户
        User user = authService.findByUsername(username);
        //验证用户名和密码
        if (user == null || !authService.validatePassword(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "用户名或密码错误");
            return ResponseEntity.ok(response);
        }
        //验证登录类型权限
        boolean isAdmin = authService.isAdmin(user.getUserType());

        if ("system".equals(loginType) && !isAdmin) {
            response.put("success", false);
            response.put("message", "该账号不是管理员，请使用用户登录");
            return ResponseEntity.ok(response);
        }

        if ("user".equals(loginType) && isAdmin) {
            response.put("success", false);
            response.put("message", "管理员账号请使用系统登录");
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

        if (authService.findByUsername(username) != null) {
            response.put("success", false);
            response.put("message", "用户名已存在");
            return ResponseEntity.ok(response);
        }

        if (!authService.isValidPassword(password)) {
            response.put("success", false);
            response.put("message", "密码不符合要求：至少6位，包含至少两个数字，不能全大写或全小写");
            return ResponseEntity.ok(response);
        }
        //创建用户对象并注册
        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setRealName(realName);
            user.setPhone(phone);
            user.setUserProfile(userProfile);

            authService.registerUser(user);

            response.put("success", true);
            response.put("message", "注册成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "注册失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
