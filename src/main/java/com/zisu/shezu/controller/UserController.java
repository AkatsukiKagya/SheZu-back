package com.zisu.shezu.controller;

import com.zisu.shezu.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.zisu.shezu.service.UserService;
import com.zisu.shezu.entity.User;
import com.zisu.shezu.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/users")  // 所有用户相关接口统一前缀
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ================== 用户 CRUD ==================

    // 查询所有用户
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // 新增用户
    @PostMapping
    public User addUser(@RequestBody User user) {
        return userService.addUser(user);
    }

    // ====== 删除用户（需要用户名+密码验证） ======
    @PostMapping("/delete")
    public ResponseEntity<?> deleteUser(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "缺少 username 或 password"));
        }

        boolean deleted = userService.deleteUserByCredentials(username, password);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } else {
            return ResponseEntity.status(403).body(Map.of("error", "用户名或密码错误，删除失败"));
        }
    }

    // ================== 登录注册 ==================

    // 注册接口
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户名已存在"));
        }
        User newUser = userService.register(user);
        return ResponseEntity.ok(Map.of(
                "message", "注册成功",
                "user", newUser.getUsername()
        ));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody User user) {
        Optional<User> userOpt = userService.findByUsername(user.getUsername());

        if (userOpt.isEmpty()) {
            // 用户名不存在
            return ResponseEntity.status(404).body(Map.of("error", "无法找到用户名"));
        }

        User u = userOpt.get();

        if (!userService.checkPassword(u, user.getPassword())) {
            // 密码错误
            return ResponseEntity.status(403).body(Map.of("error", "密码错误"));
        }

        // 登录成功
        String token = JwtUtil.generateToken(u.getUsername());
        return ResponseEntity.ok(Map.of(
                "message", "登录成功",
                "token", token
        ));
    }
}

