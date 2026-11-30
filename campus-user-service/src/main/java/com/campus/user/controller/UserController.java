package com.campus.user.controller;

import com.campus.common.result.Result;
import com.campus.user.entity.User;
import com.campus.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /** 登录 */
    @PostMapping("/login")
    public Result<User> login(@RequestBody User user) {
        return userService.login(user);
    }

    /** 全部用户（管理员） */
    @GetMapping("/list")
    public Result<List<User>> list() {
        return Result.ok(userService.listAll());
    }

    /** 按角色查询（工单服务调用，用于获取维修人员列表） */
    @GetMapping("/role/{role}")
    public Result<List<User>> listByRole(@PathVariable String role) {
        if (!userService.roleValid(role)) {
            return Result.fail("角色不合法");
        }
        return Result.ok(userService.listByRole(role));
    }

    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Long id) {
        return Result.ok(userService.getById(id));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody User user) {
        return userService.save(user);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody User user) {
        return userService.update(user);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return userService.delete(id);
    }
}
