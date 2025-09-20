package com.zisu.shezu.controller;

import com.zisu.shezu.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final UserRepository userRepository;

    public TestController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 测试数据库连接是否成功
    @GetMapping("/test/db")
    public String testDbConnection() {
        try {
            long count = userRepository.count(); // 查询用户表记录数
            return "数据库连接成功！当前用户表记录数：" + count;
        } catch (Exception e) {
            return "数据库连接失败：" + e.getMessage();
        }
    }

    @GetMapping("/test/hello")
    public String testHello() {
        try {
            return "恭喜你成功访问了一个后端的api";
        } catch (Exception e) {
            return "failed";
        }
    }
}
