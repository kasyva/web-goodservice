-- 插入管理员用户
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('admin', 'admin', '系统管理员', '系统管理员', '13800138000', '系统管理员账户');

-- 插入普通用户
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('user001', 'user001', '普通用户', '张三', '13800138001', '我是一个乐于助人的社区居民');
INSERT INTO users (username, password, user_type, real_name, phone, user_profile)
VALUES ('user002', 'user002', '普通用户', '李四', '13800138002', '愿意为社区提供各种服务');

-- 插入地域信息
-- 北京市
INSERT INTO regions (region_name, city, province) VALUES ('东城区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('西城区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('朝阳区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('丰台区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('石景山区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('海淀区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('门头沟区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('房山区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('通州区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('顺义区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('昌平区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('大兴区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('怀柔区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('平谷区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('密云区', '北京市', '北京市');
INSERT INTO regions (region_name, city, province) VALUES ('延庆区', '北京市', '北京市');

-- 上海市
INSERT INTO regions (region_name, city, province) VALUES ('黄浦区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('徐汇区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('长宁区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('静安区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('普陀区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('虹口区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('杨浦区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('浦东新区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('闵行区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('宝山区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('嘉定区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('金山区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('松江区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('青浦区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('奉贤区', '上海市', '上海市');
INSERT INTO regions (region_name, city, province) VALUES ('崇明区', '上海市', '上海市');

-- 浙江省 - 杭州市
INSERT INTO regions (region_name, city, province) VALUES ('上城区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('下城区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('江干区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('拱墅区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('西湖区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('滨江区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('萧山区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('余杭区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('富阳区', '杭州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('临安区', '杭州市', '浙江省');

-- 浙江省 - 宁波市
INSERT INTO regions (region_name, city, province) VALUES ('海曙区', '宁波市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('江北区', '宁波市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('北仑区', '宁波市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('镇海区', '宁波市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('鄞州区', '宁波市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('奉化区', '宁波市', '浙江省');

-- 浙江省 - 温州市
INSERT INTO regions (region_name, city, province) VALUES ('鹿城区', '温州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('龙湾区', '温州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('瓯海区', '温州市', '浙江省');

-- 浙江省 - 嘉兴市
INSERT INTO regions (region_name, city, province) VALUES ('南湖区', '嘉兴市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('秀洲区', '嘉兴市', '浙江省');

-- 浙江省 - 湖州市
INSERT INTO regions (region_name, city, province) VALUES ('吴兴区', '湖州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('南浔区', '湖州市', '浙江省');

-- 浙江省 - 绍兴市
INSERT INTO regions (region_name, city, province) VALUES ('越城区', '绍兴市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('柯桥区', '绍兴市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('上虞区', '绍兴市', '浙江省');

-- 浙江省 - 金华市
INSERT INTO regions (region_name, city, province) VALUES ('婺城区', '金华市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('金东区', '金华市', '浙江省');

-- 浙江省 - 衢州市
INSERT INTO regions (region_name, city, province) VALUES ('柯城区', '衢州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('衢江区', '衢州市', '浙江省');

-- 浙江省 - 舟山市
INSERT INTO regions (region_name, city, province) VALUES ('定海区', '舟山市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('普陀区', '舟山市', '浙江省');

-- 浙江省 - 台州市
INSERT INTO regions (region_name, city, province) VALUES ('�椒江区', '台州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('黄岩区', '台州市', '浙江省');
INSERT INTO regions (region_name, city, province) VALUES ('路桥区', '台州市', '浙江省');

-- 浙江省 - 丽水市
INSERT INTO regions (region_name, city, province) VALUES ('莲都区', '丽水市', '浙江省');

-- 广东省 - 广州市
INSERT INTO regions (region_name, city, province) VALUES ('荔湾区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('越秀区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('海珠区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('天河区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('白云区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('黄埔区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('番禺区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('花都区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('南沙区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('从化区', '广州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('增城区', '广州市', '广东省');

-- 广东省 - 深圳市
INSERT INTO regions (region_name, city, province) VALUES ('福田区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('罗湖区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('南山区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('宝安区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('龙岗区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('龙华区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('坪山区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('光明区', '深圳市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('大鹏新区', '深圳市', '广东省');

-- 广东省 - 珠海市
INSERT INTO regions (region_name, city, province) VALUES ('香洲区', '珠海市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('斗门区', '珠海市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('金湾区', '珠海市', '广东省');

-- 广东省 - 汕头市
INSERT INTO regions (region_name, city, province) VALUES ('龙湖区', '汕头市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('金平区', '汕头市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('濠江区', '汕头市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('潮阳区', '汕头市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('潮南区', '汕头市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('澄海区', '汕头市', '广东省');

-- 广东省 - 佛山市
INSERT INTO regions (region_name, city, province) VALUES ('禅城区', '佛山市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('南海区', '佛山市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('顺德区', '佛山市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('高明区', '佛山市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('三水区', '佛山市', '广东省');

-- 广东省 - 江门市
INSERT INTO regions (region_name, city, province) VALUES ('蓬江区', '江门市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('江海区', '江门市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('新会区', '江门市', '广东省');

-- 广东省 - 湛江市
INSERT INTO regions (region_name, city, province) VALUES ('赤坎区', '湛江市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('霞山区', '湛江市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('坡头区', '湛江市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('麻章区', '湛江市', '广东省');

-- 广东省 - 茂名市
INSERT INTO regions (region_name, city, province) VALUES ('茂南区', '茂名市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('电白区', '茂名市', '广东省');

-- 广东省 - 肇庆市
INSERT INTO regions (region_name, city, province) VALUES ('端州区', '肇庆市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('鼎湖区', '肇庆市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('高要区', '肇庆市', '广东省');

-- 广东省 - 惠州市
INSERT INTO regions (region_name, city, province) VALUES ('惠城区', '惠州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('惠阳区', '惠州市', '广东省');

-- 广东省 - 梅州市
INSERT INTO regions (region_name, city, province) VALUES ('梅江区', '梅州市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('梅县区', '梅州市', '广东省');

-- 广东省 - 汕尾市
INSERT INTO regions (region_name, city, province) VALUES ('城区', '汕尾市', '广东省');
INSERT INTO regions (region_name, city, province) VALUES ('陆丰市', '汕尾市', '广东省');

-- 广东省 - 河源市
INSERT INTO regions (region_name, city, province) VALUES ('源城区', '河源市', '广东省');

-- 广东省 - 阳江市
INSERT INTO regions (region_name, city, province) VALUES ('江城区', '阳江市', '广东省');

-- 广东省 - 清远市
INSERT INTO regions (region_name, city, province) VALUES ('清城区', '清远市', '广东省');

-- 广东省 - 东莞市
INSERT INTO regions (region_name, city, province) VALUES ('莞城区', '东莞市', '广东省');

-- 广东省 - 中山市
INSERT INTO regions (region_name, city, province) VALUES ('石岐区', '中山市', '广东省');

-- 其他省份每个一个用做测试
INSERT INTO regions (region_name, city, province) VALUES ('和平区', '天津市', '天津市');
INSERT INTO regions (region_name, city, province) VALUES ('渝中区', '重庆市', '重庆市');
INSERT INTO regions (region_name, city, province) VALUES ('长安区', '石家庄市', '河北省');
INSERT INTO regions (region_name, city, province) VALUES ('小店区', '太原市', '山西省');
INSERT INTO regions (region_name, city, province) VALUES ('回民区', '呼和浩特市', '内蒙古自治区');
INSERT INTO regions (region_name, city, province) VALUES ('沈河区', '沈阳市', '辽宁省');
INSERT INTO regions (region_name, city, province) VALUES ('朝阳区', '长春市', '吉林省');
INSERT INTO regions (region_name, city, province) VALUES ('道里区', '哈尔滨市', '黑龙江省');
INSERT INTO regions (region_name, city, province) VALUES ('玄武区', '南京市', '江苏省');
INSERT INTO regions (region_name, city, province) VALUES ('庐阳区', '合肥市', '安徽省');
INSERT INTO regions (region_name, city, province) VALUES ('鼓楼区', '福州市', '福建省');
INSERT INTO regions (region_name, city, province) VALUES ('东湖区', '南昌市', '江西省');
INSERT INTO regions (region_name, city, province) VALUES ('历下区', '济南市', '山东省');
INSERT INTO regions (region_name, city, province) VALUES ('金水区', '郑州市', '河南省');
INSERT INTO regions (region_name, city, province) VALUES ('江岸区', '武汉市', '湖北省');
INSERT INTO regions (region_name, city, province) VALUES ('芙蓉区', '长沙市', '湖南省');
INSERT INTO regions (region_name, city, province) VALUES ('青秀区', '南宁市', '广西壮族自治区');
INSERT INTO regions (region_name, city, province) VALUES ('龙华区', '海口市', '海南省');
INSERT INTO regions (region_name, city, province) VALUES ('锦江区', '成都市', '四川省');
INSERT INTO regions (region_name, city, province) VALUES ('南明区', '贵阳市', '贵州省');
INSERT INTO regions (region_name, city, province) VALUES ('五华区', '昆明市', '云南省');
INSERT INTO regions (region_name, city, province) VALUES ('莲湖区', '西安市', '陕西省');
INSERT INTO regions (region_name, city, province) VALUES ('城关区', '兰州市', '甘肃省');
INSERT INTO regions (region_name, city, province) VALUES ('城西区', '西宁市', '青海省');
INSERT INTO regions (region_name, city, province) VALUES ('兴庆区', '银川市', '宁夏回族自治区');
INSERT INTO regions (region_name, city, province) VALUES ('天山区', '乌鲁木齐市', '新疆维吾尔自治区');
INSERT INTO regions (region_name, city, province) VALUES ('城关区', '拉萨市', '西藏自治区');
INSERT INTO regions (region_name, city, province) VALUES ('中西区', '香港', '香港特别行政区');
INSERT INTO regions (region_name, city, province) VALUES ('花地玛堂区', '澳门', '澳门特别行政区');
INSERT INTO regions (region_name, city, province) VALUES ('中正区', '台北市', '台湾省');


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
