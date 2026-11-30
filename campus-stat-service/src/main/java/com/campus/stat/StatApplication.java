package com.campus.stat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 统计服务：端口 8084
 * 通过 Feign 拉取工单服务数据，实时计算看板指标
 */
@SpringBootApplication
@EnableFeignClients
public class StatApplication {

    public static void main(String[] args) {
        SpringApplication.run(StatApplication.class, args);
        System.out.println("统计服务启动成功: http://localhost:8184");
    }
}
