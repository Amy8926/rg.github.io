package com.campus.workorder.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 调用用户服务的通知接口（8081 /notice/send）
 */
@FeignClient(name = "campus-notice-client", url = "${campus.user.url:http://localhost:8181}")
public interface NoticeClient {

    @PostMapping("/notice/send")
    Result<String> send(@RequestParam("userId") Long userId,
                        @RequestParam("title") String title,
                        @RequestParam("content") String content);
}
