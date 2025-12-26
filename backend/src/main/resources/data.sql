-- 插入管理员用户
MERGE INTO users (username, password, user_type, real_name, phone, user_profile)
KEY (username)
VALUES ('admin', 'Admin001', '系统管理员', '系统管理员', '13800138000', '系统管理员账户');

-- 插入普通用户
MERGE INTO users (username, password, user_type, real_name, phone, user_profile)
KEY (username)
VALUES ('user001', 'User001', '普通用户', '张三', '13800138001', '我是一个乐于助人的社区居民');

MERGE INTO users (username, password, user_type, real_name, phone, user_profile)
KEY (username)
VALUES ('user002', 'User002', '普通用户', '李四', '13800138002', '愿意为社区提供各种服务');

-- 插入服务类型
MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE001', '管道维修', '各类管道维修服务');

MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE002', '助老服务', '为老年人提供各种帮助服务');

MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE003', '保洁服务', '室内外清洁服务');

MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE004', '就诊服务', '陪同就医等医疗服务');

MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE005', '营养餐服务', '提供营养餐配送');

MERGE INTO service_types (type_code, type_name, description)
KEY (type_code)
VALUES ('TYPE006', '定期接送服务', '定期接送服务');

-- 插入地域信息
-- 北京市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('东城区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('西城区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('朝阳区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('丰台区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('石景山区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('海淀区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('门头沟区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('房山区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('通州区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('顺义区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('昌平区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('大兴区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('怀柔区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('平谷区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('密云区', '北京市', '北京市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('延庆区', '北京市', '北京市');

-- 上海市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('黄浦区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('徐汇区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('长宁区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('静安区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('普陀区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('虹口区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('杨浦区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('浦东新区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('闵行区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('宝山区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('嘉定区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('金山区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('松江区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('青浦区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('奉贤区', '上海市', '上海市');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('崇明区', '上海市', '上海市');

-- 浙江省 - 杭州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('上城区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('下城区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('江干区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('拱墅区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('西湖区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('滨江区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('萧山区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('余杭区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('富阳区', '杭州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('临安区', '杭州市', '浙江省');


-- 浙江省 - 宁波市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('海曙区', '宁波市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('江北区', '宁波市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('北仑区', '宁波市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('镇海区', '宁波市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('鄞州区', '宁波市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('奉化区', '宁波市', '浙江省');

-- 浙江省 - 温州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('鹿城区', '温州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('龙湾区', '温州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('瓯海区', '温州市', '浙江省');

-- 浙江省 - 嘉兴市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('南湖区', '嘉兴市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('秀洲区', '嘉兴市', '浙江省');

-- 浙江省 - 湖州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('吴兴区', '湖州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('南浔区', '湖州市', '浙江省');

-- 浙江省 - 绍兴市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('越城区', '绍兴市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('柯桥区', '绍兴市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('上虞区', '绍兴市', '浙江省');

-- 浙江省 - 金华市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('婺城区', '金华市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('金东区', '金华市', '浙江省');

-- 浙江省 - 衢州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('柯城区', '衢州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('衢江区', '衢州市', '浙江省');

-- 浙江省 - 舟山市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('定海区', '舟山市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('普陀区', '舟山市', '浙江省');

-- 浙江省 - 台州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('椒江区', '台州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('黄岩区', '台州市', '浙江省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('路桥区', '台州市', '浙江省');

-- 浙江省 - 丽水市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('莲都区', '丽水市', '浙江省');

-- 广东省 - 广州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('荔湾区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('越秀区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('海珠区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('天河区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('白云区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('黄埔区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('番禺区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('花都区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('南沙区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('从化区', '广州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('增城区', '广州市', '广东省');

-- 广东省 - 深圳市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('福田区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('罗湖区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('南山区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('宝安区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('龙岗区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('龙华区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('坪山区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('光明区', '深圳市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('大鹏新区', '深圳市', '广东省');

-- 广东省 - 珠海市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('香洲区', '珠海市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('斗门区', '珠海市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('金湾区', '珠海市', '广东省');

-- 广东省 - 汕头市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('龙湖区', '汕头市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('金平区', '汕头市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('濠江区', '汕头市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('潮阳区', '汕头市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('潮南区', '汕头市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('澄海区', '汕头市', '广东省');

-- 广东省 - 佛山市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('禅城区', '佛山市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('南海区', '佛山市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('顺德区', '佛山市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('高明区', '佛山市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('三水区', '佛山市', '广东省');

-- 广东省 - 江门市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('蓬江区', '江门市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('江海区', '江门市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('新会区', '江门市', '广东省');

-- 广东省 - 湛江市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('赤坎区', '湛江市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('霞山区', '湛江市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('坡头区', '湛江市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('麻章区', '湛江市', '广东省');

-- 广东省 - 茂名市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('茂南区', '茂名市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('电白区', '茂名市', '广东省');

-- 广东省 - 肇庆市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('端州区', '肇庆市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('鼎湖区', '肇庆市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('高要区', '肇庆市', '广东省');

-- 广东省 - 惠州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('惠城区', '惠州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('惠阳区', '惠州市', '广东省');

-- 广东省 - 梅州市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('梅江区', '梅州市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('梅县区', '梅州市', '广东省');

-- 广东省 - 汕尾市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('城区', '汕尾市', '广东省');
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('陆丰市', '汕尾市', '广东省');

-- 广东省 - 河源市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('源城区', '河源市', '广东省');

-- 广东省 - 阳江市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('江城区', '阳江市', '广东省');

-- 广东省 - 清远市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('清城区', '清远市', '广东省');

-- 广东省 - 东莞市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('莞城区', '东莞市', '广东省');

-- 广东省 - 中山市
MERGE INTO regions (region_name, city, province) KEY (region_name, city) VALUES ('石岐区', '中山市', '广东省');

-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (2, 1, '管道维修', '家里水龙头漏水，需要维修', '厕所水龙头一直漏水，希望有经验的师傅帮忙维修一下', 0);

-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (2, 2, '助老服务', '帮老人买菜和购物', '希望有爱心人士帮助家中老人买菜和购物，每周2-3次', 0);

-- INSERT INTO service_requests (user_id, region_id, service_type, title, description, status)
-- VALUES (3, 3, '保洁服务', '需要全屋深度清洁', '搬家后需要彻底清洁，包括厨房、卫生间等', 0);


-- INSERT INTO service_responses (request_id, user_id, description, status)
-- VALUES (1, 3, '我有多年的维修经验，可以帮您修理水龙头', 0);

-- INSERT INTO service_responses (request_id, user_id, description, status)
-- VALUES (2, 2, '我可以帮忙采购，每周固定时间上门', 0);

-- INSERT INTO successful_services (request_id, request_user_id, response_id, response_user_id, accept_date)
-- VALUES (1, 2, 1, 3, '2024-01-15');


-- -- 测试数据：服务需求（不指定ID，让数据库自动分配）
-- MERGE INTO service_requests (id, user_id, region_id, service_type, title, description, required_time, status)
-- KEY (id)
-- VALUES (1, 2, 1, '管道维修', '家里水龙头漏水，需要维修', '厕所水龙头一直漏水，希望有经验的师傅帮忙维修一下', '2024-01-20 10:00:00', 0);

-- MERGE INTO service_requests (id, user_id, region_id, service_type, title, description, required_time, status)
-- KEY (id)
-- VALUES (2, 2, 2, '助老服务', '帮老人买菜和购物', '希望有爱心人士帮助家中老人买菜和购物，每周2-3次', '2024-01-25 09:00:00', 0);

-- MERGE INTO service_requests (id, user_id, region_id, service_type, title, description, required_time, status)
-- KEY (id)
-- VALUES (3, 3, 3, '保洁服务', '需要全屋深度清洁', '搬家后需要彻底清洁，包括厨房、卫生间等', '2024-02-01 14:00:00', 0);

-- -- 测试数据：服务响应
-- MERGE INTO service_responses (id, request_id, user_id, description, status)
-- KEY (id)
-- VALUES (1, 1, 3, '我有多年的维修经验，可以帮您修理水龙头', 0);

-- MERGE INTO service_responses (id, request_id, user_id, description, status)
-- KEY (id)
-- VALUES (2, 2, 2, '我可以帮忙采购，每周固定时间上门', 0);

-- -- 测试数据：成功服务记录
-- MERGE INTO successful_services (id, request_id, request_user_id, response_id, response_user_id, accept_date)
-- KEY (id)
-- VALUES (1, 1, 2, 1, 3, '2024-01-15');

-- -- -- 设置自增序列从10开始，为测试数据预留1-9的ID空间
-- -- ALTER TABLE service_requests ALTER COLUMN id RESTART WITH 4;
-- -- ALTER TABLE service_responses ALTER COLUMN id RESTART WITH 3;
-- -- ALTER TABLE successful_services ALTER COLUMN id RESTART WITH 2;
