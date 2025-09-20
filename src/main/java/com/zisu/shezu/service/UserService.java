package com.zisu.shezu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.zisu.shezu.entity.User;
import com.zisu.shezu.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // Lombok 注解自动生成构造器
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder; // 注入密码加密器

    // ====== 新增 ======
    public User addUser(User user) {
        return userRepository.save(user);
    }

    // ====== 查询所有用户 ======
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ====== 查询用户是否存在 ======
    public boolean existsByUsername(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // ====== 匹配密码 ======
    public boolean checkPassword(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    /**
     * 根据用户名和密码删除用户
     * @return true 删除成功，false 用户名或密码不匹配
     */
    public boolean deleteUserByCredentials(String username, String rawPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {
                userRepository.delete(user);
                return true;
            }
        }
        return false;
    }


    // ====== 注册 ======
    public User register(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // ====== 登录 ======

    // 登录验证
    public Optional<User> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()));
    }
}
