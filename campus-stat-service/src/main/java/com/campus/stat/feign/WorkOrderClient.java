package com.campus.stat.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

/**
 * 调用工单服务（8082）获取全部工单
 */
@FeignClient(name = "campus-workorder-service", url = "${campus.workorder.url:http://localhost:8182}")
public interface WorkOrderClient {

    @GetMapping("/workorder/all")
    Result<List<Map<String, Object>>> all();
}
