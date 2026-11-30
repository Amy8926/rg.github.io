package com.campus.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String realName;

    /** ROLE_USER 普通用户 / ROLE_REPAIR 维修人员 / ROLE_ADMIN 管理员 */
    private String role;

    private String phone;

    /** 所属校区/楼栋 */
    private String dept;

    /** 1 启用 0 禁用 */
    private Integer status;

    private LocalDateTime createTime;
}
