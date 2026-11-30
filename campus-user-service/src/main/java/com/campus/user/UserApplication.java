package com.campus.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户服务启动类：端口 8081
 * 负责账号、角色权限、校区楼栋、消息通知
 */
@SpringBootApplication
@MapperScan("com.campus.user.mapper")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
        System.out.println("用户服务启动成功: http://localhost:8181");
    }
}
