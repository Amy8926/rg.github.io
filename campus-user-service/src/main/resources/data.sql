-- 初始账号（密码均为明文，演示用）
INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time)
VALUES ('student', '123456', '张同学', 'ROLE_USER', '13800000001', '东校区 3 号宿舍楼', 1, CURRENT_TIMESTAMP);

INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time)
VALUES ('teacher', '123456', '李老师', 'ROLE_USER', '13800000002', '西校区 教学楼 A301', 1, CURRENT_TIMESTAMP);

INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time)
VALUES ('repair01', '123456', '王师傅（水电）', 'ROLE_REPAIR', '13800000003', '后勤维修一班', 1, CURRENT_TIMESTAMP);

INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time)
VALUES ('repair02', '123456', '赵师傅（网络）', 'ROLE_REPAIR', '13800000004', '后勤维修二班', 1, CURRENT_TIMESTAMP);

INSERT INTO sys_user (username, password, real_name, role, phone, dept, status, create_time)
VALUES ('admin', '123456', '系统管理员', 'ROLE_ADMIN', '13800000005', '后勤管理处', 1, CURRENT_TIMESTAMP);
