-- ============================================================
-- 校园智能工单运维平台 · MySQL 初始化脚本
-- 使用方法：MySQL 8.x 中执行本文件（或 docker-compose 自动执行）
-- 执行后把各服务 application.yml 切换为 MySQL 配置，
-- 并把 spring.sql.init.mode 改为 never（避免重复执行演示数据）
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_workorder DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_workorder;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（演示为明文，生产需加密）',
    real_name   VARCHAR(50)  COMMENT '姓名',
    role        VARCHAR(20)  COMMENT 'ROLE_USER 普通用户 / ROLE_REPAIR 维修人员 / ROLE_ADMIN 管理员',
    phone       VARCHAR(20)  COMMENT '联系方式',
    dept        VARCHAR(100) COMMENT '所属校区 / 楼栋 / 班组',
    status      INT DEFAULT 1 COMMENT '1 启用 0 禁用',
    create_time DATETIME,
    UNIQUE KEY uk_username (username)
) COMMENT '用户表';

-- ----------------------------
-- 2. 消息通知表
-- ----------------------------
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT COMMENT '接收人',
    title       VARCHAR(100),
    content     VARCHAR(500),
    is_read     INT DEFAULT 0 COMMENT '0 未读 1 已读',
    create_time DATETIME
) COMMENT '消息通知表';

-- ----------------------------
-- 3. 工单表
-- ----------------------------
DROP TABLE IF EXISTS work_order;
CREATE TABLE work_order (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(40)   COMMENT '工单号',
    user_id         BIGINT        COMMENT '报修人ID',
    user_name       VARCHAR(50)   COMMENT '报修人姓名',
    user_phone      VARCHAR(20)   COMMENT '报修人电话',
    fault_desc      VARCHAR(1000) COMMENT '故障描述',
    img_url         VARCHAR(500)  COMMENT '故障图片',
    fault_location  VARCHAR(200)  COMMENT '故障位置',
    location_type   VARCHAR(20)   COMMENT '宿舍/教室/实验室/公共区域',
    remark          VARCHAR(500)  COMMENT '备注',
    order_status    VARCHAR(20)   COMMENT 'WAIT_DISPATCH/WAIT_ACCEPT/REPAIRING/WAIT_EVALUATE/FINISHED/CANCELED',
    repair_user_id  BIGINT        COMMENT '维修人员ID',
    repair_user_name VARCHAR(50)  COMMENT '维修人员姓名',
    ai_classify     VARCHAR(20)   COMMENT 'AI 故障分类',
    ai_level        VARCHAR(10)   COMMENT 'AI 紧急等级 HIGH/MID/LOW',
    ai_summary      VARCHAR(300)  COMMENT 'AI 故障摘要',
    ai_case         VARCHAR(500)  COMMENT 'AI 推荐相似案例',
    create_time     DATETIME,
    accept_time     DATETIME,
    finish_time     DATETIME,
    repair_result   VARCHAR(1000) COMMENT '维修处理结果',
    repair_img_url  VARCHAR(500)  COMMENT '维修现场照片',
    score           INT           COMMENT '评价星级 1-5',
    comment_content VARCHAR(500)  COMMENT '评价内容',
    evaluate_time   DATETIME,
    KEY idx_user (user_id),
    KEY idx_repair (repair_user_id),
    KEY idx_status (order_status)
) COMMENT '工单表';

-- ----------------------------
-- 4. 知识库表
-- ----------------------------
DROP TABLE IF EXISTS knowledge;
CREATE TABLE knowledge (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    fault_type   VARCHAR(20)   COMMENT '故障类型',
    fault_desc   VARCHAR(500)  COMMENT '故障现象',
    solve_method VARCHAR(1000) COMMENT '处理方案',
    ref_count    INT DEFAULT 0 COMMENT '引用次数',
    create_time  DATETIME
) COMMENT '维修知识库';

-- ----------------------------
-- 5. 初始数据（密码统一 123456）
-- ----------------------------
INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time) VALUES
('student',  '123456', '张同学',        'ROLE_USER',   '13800000001', '东校区 3 号宿舍楼',  1, NOW()),
('teacher',  '123456', '李老师',        'ROLE_USER',   '13800000002', '西校区 教学楼 A301', 1, NOW()),
('repair01', '123456', '王师傅（水电）', 'ROLE_REPAIR', '13800000003', '后勤维修一班',      1, NOW()),
('repair02', '123456', '赵师傅（网络）', 'ROLE_REPAIR', '13800000004', '后勤维修二班',      1, NOW()),
('admin',    '123456', '系统管理员',     'ROLE_ADMIN',  '13800000005', '后勤管理处',        1, NOW());

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026001', 1, '张同学', '13800000001', '宿舍空调漏水，地面都是水', '东校区3号宿舍楼302', '宿舍',
        'FINISHED', '水电', 'HIGH', '宿舍空调漏水，地面都是水', '历史案例：空调冷凝水管堵塞，清理排水管即可', NOW());

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, repair_user_id, repair_user_name, ai_classify, ai_level, ai_summary, ai_case,
                        create_time, accept_time, finish_time, repair_result, score, comment_content)
VALUES ('WO2026002', 2, '李老师', '13800000002', '实验室网络无法连接，交换机指示灯不亮', '西校区实验楼B204', '实验室',
        'FINISHED', 4, '赵师傅（网络）', '网络', 'MID', '实验室网络断开，交换机异常', '历史案例：交换机断电重启后恢复',
        NOW(), NOW(), NOW(), '更换交换机电源适配器，网络恢复正常', 5, '师傅很专业，处理很快');

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026003', 1, '张同学', '13800000001', '教室投影仪无法开机，电源灯闪烁', '东校区教学楼A301', '教室',
        'WAIT_DISPATCH', '设备', 'LOW', '教室投影仪无法开机', '历史案例：投影仪电源模块故障，需更换', NOW());

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, repair_user_id, repair_user_name, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026004', 2, '李老师', '13800000002', '走廊灯具闪烁不定，影响晚自习', '西校区教学楼走廊', '公共区域',
        'WAIT_ACCEPT', 3, '王师傅（水电）', '水电', 'MID', '走廊灯具闪烁', '历史案例：灯管老化更换灯管', NOW());

INSERT INTO knowledge (fault_type, fault_desc, solve_method, ref_count, create_time) VALUES
('水电', '空调漏水', '拆开内机检查冷凝水管，清除堵塞物后试水', 12, NOW()),
('网络', '交换机不亮', '检查电源适配器输出电压，更换损坏适配器', 8, NOW()),
('设备', '投影仪无法开机', '检查电源模块与灯泡寿命，必要时更换电源板', 5, NOW());
