package com.campus.workorder.feign;

import com.campus.common.result.Result;
import com.campus.workorder.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 调用用户服务（8081）
 */
@FeignClient(name = "campus-user-service", url = "${campus.user.url:http://localhost:8181}")
public interface UserClient {

    @GetMapping("/user/role/{role}")
    Result<List<UserDTO>> listByRole(@PathVariable("role") String role);
}
