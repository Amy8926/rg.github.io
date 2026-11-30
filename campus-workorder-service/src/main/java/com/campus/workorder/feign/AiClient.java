package com.campus.workorder.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * 调用 AI 辅助服务（8083）
 */
@FeignClient(name = "campus-ai-service", url = "${campus.ai.url:http://localhost:8183}")
public interface AiClient {

    @PostMapping("/ai/analyze")
    Result<Map<String, Object>> analyze(@RequestBody Map<String, String> body);
}
