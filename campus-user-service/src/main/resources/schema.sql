-- 用户服务表结构（H2 / MySQL 通用）
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20),
    phone VARCHAR(20),
    dept VARCHAR(100),
    status INT DEFAULT 1,
    create_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    title VARCHAR(100),
    content VARCHAR(500),
    is_read INT DEFAULT 0,
    create_time TIMESTAMP
);
