package com.campus.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.constant.OrderConst;
import com.campus.common.result.Result;
import com.campus.user.entity.User;
import com.campus.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    /** 登录：校验账号、密码、账号状态 */
    public Result<User> login(User param) {
        if (param == null || param.getUsername() == null || param.getPassword() == null) {
            return Result.fail("账号或密码不能为空");
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, param.getUsername().trim())
                .eq(User::getPassword, param.getPassword().trim()));
        if (user == null) {
            return Result.fail("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.fail("账号已被禁用，请联系管理员");
        }
        // 演示环境直接返回用户信息，前端保存 user.id 作为登录凭证
        // 生产环境可替换为 JWT：https://github.com/jwtk/jjwt
        return Result.ok("登录成功", user);
    }

    public List<User> listAll() {
        return userMapper.selectList(new LambdaQueryWrapper<User>().orderByAsc(User::getId));
    }

    public List<User> listByRole(String role) {
        return userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, role));
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    public Result<String> save(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return Result.fail("账号不能为空");
        }
        long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            return Result.fail("账号已存在");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        return Result.ok("新增成功", user.getId() + "");
    }

    public Result<String> update(User user) {
        userMapper.updateById(user);
        return Result.ok("修改成功", null);
    }

    public Result<String> delete(Long id) {
        userMapper.deleteById(id);
        return Result.ok("删除成功", null);
    }

    /** 仅允许三类角色 */
    public boolean roleValid(String role) {
        return OrderConst.ROLE_USER.equals(role)
                || OrderConst.ROLE_REPAIR.equals(role)
                || OrderConst.ROLE_ADMIN.equals(role);
    }
}
