package com.campus.workorder.dto;

import lombok.Data;

/**
 * 用户服务返回的用户精简信息
 */
@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private String role;
    private String phone;
    private String dept;
}
