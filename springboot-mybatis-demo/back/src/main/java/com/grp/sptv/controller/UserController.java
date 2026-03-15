package com.grp.sptv.controller;
import com.grp.sptv.model.LoginRequest;
import com.grp.sptv.model.Suggestion;
import com.grp.sptv.model.User;
import com.grp.sptv.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

//    @PostMapping("/login")
//    public String login(@RequestBody User user) {
//        // 查找用户是否已存在
//        User existingUser = userService.findByUsername(user.getUsername());
//        if (existingUser == null) {
//            // 如果用户不存在，则注册新用户
//            userService.addUser(user);
//            return "User registered successfully!";
//        } else {
//            // 如果用户存在，则验证密码是否正确
//            if (existingUser.getPassword().equals(user.getPassword())) {
//                return "Login successful!";
//            } else {
//                return "Incorrect password!";
//            }
//        }
//    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestBody Suggestion suggestion) {
        boolean isUploaded = userService.upload(suggestion);

        Map<String, Object> response = new HashMap<>();
        if (isUploaded) {
            response.put("success", true);
            response.put("message", "上传成功");
            return ResponseEntity.ok(response); // 返回200状态码和成功信息
        } else {
            response.put("success", false);
            response.put("message", "上传失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // 返回500状态码和失败信息
        }
    }

    // UserController.java 新增接口
    @GetMapping("/list")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/getUser")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();

        String sn = loginRequest.getsn();
        String password = loginRequest.getPassword();

        // 验证账号密码是否正确
        User user = userService.authenticateUser(sn, password);

        if (user != null) {
            // 账号密码正确，返回用户资料
            response.put("success", true);
            response.put("user", user);
        } else {
            // 账号密码不正确
            response.put("success", false);
            response.put("message", "账号或密码错误");
        }
        return ResponseEntity.ok(response);
    }

//    @PostMapping("/updateUsername")
//    public ResponseEntity<Map<String, Object>> updateUsername(@RequestBody LoginRequest loginRequest) {
//        Map<String, Object> response = new HashMap<>();
//
//        Integer id = loginRequest.getId();
//        String name = loginRequest.getname();
//
//        userService.updateUsername(id, name);
//
//        return null;
//    }
@PostMapping("/updateUsername")
public ResponseEntity<String> updateUsername(@RequestBody Map<String, Object> payload) {
    Integer id = (Integer) payload.get("id");
    String name = (String) payload.get("name");

    // 调用服务层更新用户名
    boolean updated = userService.updateUsername(id, name);

    if (updated) {
        return ResponseEntity.ok("Username updated successfully");
    } else {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found or update failed");
    }
}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        User isLoggedIn = userService.login(user);
        if (isLoggedIn == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("登录失败，用户未找到");
        }
        return ResponseEntity.ok(isLoggedIn);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        user.setRole(2);
        boolean isRegistered = userService.register(user);
        Map<String, Object> response = new HashMap<>();
        if (isRegistered) {
            response.put("success", true);
            response.put("message", "注册成功");
            return ResponseEntity.status(HttpStatus.CREATED).body(response); // 返回200状态码和成功信息
        } else {
            response.put("success", false);
            response.put("message", "注册失败");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response); // 返回500状态码和失败信息
        }
    }

    @PostMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestBody Map<String, Object> payload) {
        String newPassword = (String) payload.get("newPassword");
        Integer userId = (Integer) payload.get("id");
        boolean updated = userService.updatePassword(userId, newPassword);
        if (updated) {
            return ResponseEntity.ok("Username updated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found or update failed");
        }
    }
}
