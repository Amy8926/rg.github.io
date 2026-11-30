package com.campus.workorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 工单核心服务：端口 8082
 * 负责工单提交、AI 调用、派单、接单、完工、评价、知识库
 */
@SpringBootApplication
@EnableFeignClients
@MapperScan("com.campus.workorder.mapper")
public class WorkOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkOrderApplication.class, args);
        System.out.println("工单服务启动成功: http://localhost:8182");
    }
}
