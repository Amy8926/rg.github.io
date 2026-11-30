package com.campus.stat.controller;

import com.campus.common.result.Result;
import com.campus.stat.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/stat")
public class StatController {

    @Resource
    private StatService statService;

    /** 统计看板：工单总量、完成率、满意度、故障类型分布、平均维修时长 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statService.dashboard());
    }
}
