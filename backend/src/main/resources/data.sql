-- 插入管理员用户
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('admin', 'admin', '系统管理员', '系统管理员', '13800138000', '系统管理员账户');

-- 插入普通用户
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('user001', 'user001', '普通用户', '张三', '13800138001', '我是一个乐于助人的社区居民');
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('user002', 'user002', '普通用户', '李四', '13800138002', '愿意为社区提供各种服务');

-- 插入地域信息
INSERT INTO regions (region_code, region_name, city, province)
VALUES ('BJ001', '东城区', '北京市', '北京市');
INSERT INTO regions (region_code, region_name, city, province)
VALUES ('BJ002', '西城区', '北京市', '北京市');
INSERT INTO regions (region_code, region_name, city, province)
VALUES ('BJ003', '朝阳区', '北京市', '北京市');
INSERT INTO regions (region_code, region_name, city, province)
VALUES ('SH001', '黄浦区', '上海市', '上海市');

-- 插入服务类型
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE001', '管道维修', '各类管道维修服务');
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE002', '助老服务', '为老年人提供各种帮助服务');
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE003', '保洁服务', '室内外清洁服务');
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE004', '就诊服务', '陪同就医等医疗服务');
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE005', '营养餐服务', '提供营养餐配送');
INSERT INTO service_types (type_code, type_name, description)
VALUES ('TYPE006', '定期接送服务', '定期接送服务');

-- 插入测试数据：我需要服务需求（已注释，避免自动创建测试数据）
-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (2, 1, '管道维修', '家里水龙头漏水，需要维修', '厕所水龙头一直漏水，希望有经验的师傅帮忙维修一下', 0);

-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (2, 2, '助老服务', '帮老人买菜和购物', '希望有爱心人士帮助家中老人买菜和购物，每周2-3次', 0);

-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (3, 3, '保洁服务', '需要全屋深度清洁', '搬家后需要彻底清洁，包括厨房、卫生间等', 0);

-- 插入测试数据：我服务响应（已注释，避免自动创建测试数据）
-- INSERT INTO service_responses (request_id, user_id, description, status)
-- VALUES (1, 3, '我有多年的维修经验，可以帮您修理水龙头', 0);

-- INSERT INTO service_responses (request_id, user_id, description, status)
-- VALUES (2, 2, '我可以帮忙采购，每周固定时间上门', 0);

-- 插入测试数据：成功的服务（已注释，避免自动创建测试数据）
-- INSERT INTO successful_services (request_id, request_user_id, response_id, response_user_id, accept_date)
-- VALUES (1, 2, 1, 3, '2024-01-15');
