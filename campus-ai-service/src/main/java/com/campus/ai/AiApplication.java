package com.campus.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI 辅助服务：端口 8083
 * 提供故障分类、紧急等级判定、文本摘要、相似案例推荐
 * 默认使用规则引擎（可离线运行）；如需接入大模型见 AiService 注释
 */
@SpringBootApplication
public class AiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
        System.out.println("AI 辅助服务启动成功: http://localhost:8183");
    }
}
