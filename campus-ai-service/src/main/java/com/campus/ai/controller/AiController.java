package com.campus.ai.controller;

import com.campus.ai.service.AiService;
import com.campus.common.result.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private AiService aiService;

    /**
     * AI 分析接口
     * 入参：{"text": "故障描述"}
     * 出参：classify / level / summary / historyCase / suggestTeam / confidence
     */
    @PostMapping("/analyze")
    public Result<Map<String, Object>> analyze(@RequestBody Map<String, String> body) {
        String text = body == null ? "" : body.getOrDefault("text", "");
        return Result.ok(aiService.analyze(text));
    }

    /** 健康检查 */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", "UP");
        map.put("model", "rule-based-mock（可替换为大模型 API）");
        return Result.ok(map);
    }
}
