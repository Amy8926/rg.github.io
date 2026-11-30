-- 工单服务表结构（H2 / MySQL 通用）
CREATE TABLE IF NOT EXISTS work_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(40),
    user_id BIGINT,
    user_name VARCHAR(50),
    user_phone VARCHAR(20),
    fault_desc VARCHAR(1000),
    img_url VARCHAR(500),
    fault_location VARCHAR(200),
    location_type VARCHAR(20),
    remark VARCHAR(500),
    order_status VARCHAR(20),
    repair_user_id BIGINT,
    repair_user_name VARCHAR(50),
    ai_classify VARCHAR(20),
    ai_level VARCHAR(10),
    ai_summary VARCHAR(300),
    ai_case VARCHAR(500),
    create_time TIMESTAMP,
    accept_time TIMESTAMP,
    finish_time TIMESTAMP,
    repair_result VARCHAR(1000),
    repair_img_url VARCHAR(500),
    score INT,
    comment_content VARCHAR(500),
    evaluate_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS knowledge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fault_type VARCHAR(20),
    fault_desc VARCHAR(500),
    solve_method VARCHAR(1000),
    ref_count INT DEFAULT 0,
    create_time TIMESTAMP
);
