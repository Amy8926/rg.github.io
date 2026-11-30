-- 演示数据
INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026001', 1, '张同学', '13800000001', '宿舍空调漏水，地面都是水', '东校区3号宿舍楼302', '宿舍',
        'FINISHED', '水电', 'HIGH', '宿舍空调漏水，地面都是水', '历史案例：空调冷凝水管堵塞，清理排水管即可', DATEADD('DAY', -5, CURRENT_TIMESTAMP));

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, repair_user_id, repair_user_name, ai_classify, ai_level, ai_summary, ai_case,
                        create_time, accept_time, finish_time, repair_result, score, comment_content)
VALUES ('WO2026002', 2, '李老师', '13800000002', '实验室网络无法连接，交换机指示灯不亮', '西校区实验楼B204', '实验室',
        'FINISHED', 4, '赵师傅（网络）', '网络', 'MID', '实验室网络断开，交换机异常', '历史案例：交换机断电重启后恢复',
        DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP),
        '更换交换机电源适配器，网络恢复正常', 5, '师傅很专业，处理很快');

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026003', 1, '张同学', '13800000001', '教室投影仪无法开机，电源灯闪烁', '东校区教学楼A301', '教室',
        'WAIT_DISPATCH', '设备', 'LOW', '教室投影仪无法开机', '历史案例：投影仪电源模块故障，需更换', DATEADD('DAY', -1, CURRENT_TIMESTAMP));

INSERT INTO work_order (order_no, user_id, user_name, user_phone, fault_desc, fault_location, location_type,
                        order_status, repair_user_id, repair_user_name, ai_classify, ai_level, ai_summary, ai_case, create_time)
VALUES ('WO2026004', 2, '李老师', '13800000002', '走廊灯具闪烁不定，影响晚自习', '西校区教学楼走廊', '公共区域',
        'WAIT_ACCEPT', 3, '王师傅（水电）', '水电', 'MID', '走廊灯具闪烁', '历史案例：灯管老化更换灯管', DATEADD('HOUR', -6, CURRENT_TIMESTAMP));

INSERT INTO knowledge (fault_type, fault_desc, solve_method, ref_count, create_time)
VALUES ('水电', '空调漏水', '拆开内机检查冷凝水管，清除堵塞物后试水', 12, DATEADD('DAY', -20, CURRENT_TIMESTAMP));
INSERT INTO knowledge (fault_type, fault_desc, solve_method, ref_count, create_time)
VALUES ('网络', '交换机不亮', '检查电源适配器输出电压，更换损坏适配器', 8, DATEADD('DAY', -12, CURRENT_TIMESTAMP));
INSERT INTO knowledge (fault_type, fault_desc, solve_method, ref_count, create_time)
VALUES ('设备', '投影仪无法开机', '检查电源模块与灯泡寿命，必要时更换电源板', 5, DATEADD('DAY', -6, CURRENT_TIMESTAMP));
