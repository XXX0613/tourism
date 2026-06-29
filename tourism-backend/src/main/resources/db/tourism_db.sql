CREATE DATABASE IF NOT EXISTS tourism_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourism_db;

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(100) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT '',
  `phone` VARCHAR(20) DEFAULT '',
  `email` VARCHAR(100) DEFAULT '',
  `avatar` VARCHAR(255) DEFAULT '',
  `role` VARCHAR(20) DEFAULT 'user',
  `status` INT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `description` VARCHAR(255) DEFAULT '',
  `sort` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `tour_route`;
CREATE TABLE `tour_route` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `cover_image` VARCHAR(255) DEFAULT '',
  `category_id` BIGINT DEFAULT NULL,
  `price` DECIMAL(10,2) DEFAULT 0,
  `original_price` DECIMAL(10,2) DEFAULT 0,
  `days` INT DEFAULT 1,
  `destination` VARCHAR(100) DEFAULT '',
  `description` TEXT,
  `schedule` TEXT,
  `notice` TEXT,
  `images` TEXT,
  `tags` VARCHAR(255) DEFAULT '',
  `sales` INT DEFAULT 0,
  `status` INT DEFAULT 1,
  `is_hot` INT DEFAULT 0,
  `is_recommend` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(32) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `route_id` BIGINT NOT NULL,
  `route_title` VARCHAR(100) DEFAULT '',
  `travel_date` DATE DEFAULT NULL,
  `people_count` INT DEFAULT 1,
  `total_price` DECIMAL(10,2) DEFAULT 0,
  `contact_name` VARCHAR(50) DEFAULT '',
  `contact_phone` VARCHAR(20) DEFAULT '',
  `status` VARCHAR(20) DEFAULT 'pending',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `route_id` BIGINT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_route` (`user_id`, `route_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `cover_image` VARCHAR(255) DEFAULT '',
  `summary` VARCHAR(500) DEFAULT '',
  `content` LONGTEXT,
  `type` VARCHAR(20) DEFAULT 'news',
  `status` INT DEFAULT 1,
  `view_count` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) DEFAULT '',
  `image_url` VARCHAR(255) DEFAULT '',
  `link_url` VARCHAR(255) DEFAULT '',
  `sort` INT DEFAULT 0,
  `status` INT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', MD5('admin123'), '系统管理员', 'admin');

INSERT INTO `category` (`name`, `description`, `sort`) VALUES
('国内游', '国内热门旅游线路', 1),
('出境游', '海外精品旅游线路', 2),
('周边游', '周边短途休闲旅游', 3),
('定制游', '个性化定制旅游', 4);

INSERT INTO `tour_route` (`title`, `cover_image`, `category_id`, `price`, `original_price`, `days`, `destination`, `description`, `schedule`, `notice`, `images`, `tags`, `sales`, `status`, `is_hot`, `is_recommend`) VALUES
('桂林山水甲天下4日游', 'https://picsum.photos/seed/photo-1537531383496-f4749b88b230/800/500', 1, 1899.00, 2399.00, 4, '桂林', '桂林山水甲天下，乘船游览漓江，感受阳朔西街风情', '第一天：抵达桂林，游览象鼻山\n第二天：乘船游漓江至阳朔\n第三天：阳朔骑行，银子岩\n第四天：龙脊梯田，返程', '请携带身份证，注意防晒', '["https://picsum.photos/seed/photo-1537531383496-f4749b88b230/800/500","https://picsum.photos/seed/photo-1529921879218-f99546d2a38e/800/500"]', '热门,推荐', 328, 1, 1, 1),
('三亚浪漫海岛5日游', 'https://picsum.photos/seed/photo-1540202404-a2f29016b523/800/500', 1, 2999.00, 3599.00, 5, '三亚', '阳光沙滩海浪，享受热带海岛度假时光', '第一天：抵达三亚，自由活动\n第二天：蜈支洲岛一日游\n第三天：南山寺+天涯海角\n第四天：亚龙湾潜水\n第五天：免税店购物，返程', '注意防晒，自备泳衣', '["https://picsum.photos/seed/photo-1540202404-a2f29016b523/800/500","https://picsum.photos/seed/photo-1507525428034-b723cf961d3e/800/500"]', '热门,海岛', 456, 1, 1, 1),
('云南丽江大理6日游', 'https://picsum.photos/seed/photo-1528164344705-47542687000d/800/500', 1, 3299.00, 3999.00, 6, '云南', '丽江古城、大理洱海、玉龙雪山', '详细行程见正文', '高原地区注意防寒', '["https://picsum.photos/seed/photo-1528164344705-47542687000d/800/500","https://picsum.photos/seed/photo-1559827266-dfddfae44e28/800/500"]', '热门,推荐', 287, 1, 1, 0),
('泰国曼谷芭提雅7日游', 'https://picsum.photos/seed/photo-1506665531195-3566af2b4dfa/800/500', 2, 4599.00, 5599.00, 7, '泰国', '大皇宫、芭提雅海滩、人妖秀', '详细行程见正文', '需要护照，提前办理签证', '["https://picsum.photos/seed/photo-1506665531195-3566af2b4dfa/800/500","https://picsum.photos/seed/photo-1552465011-b4e21bf6e79a/800/500"]', '出境,海岛', 198, 1, 1, 0),
('日本东京大阪6日游', 'https://picsum.photos/seed/photo-1540959733332-eab4deabeeaf/800/500', 2, 6999.00, 7999.00, 6, '日本', '东京迪士尼、富士山、大阪心斋桥', '详细行程见正文', '需要护照，提前办理签证', '["https://picsum.photos/seed/photo-1540959733332-eab4deabeeaf/800/500","https://picsum.photos/seed/photo-1493976040374-85c8e12f0c0e/800/500"]', '出境,购物', 156, 1, 0, 0),
('杭州西湖乌镇3日游', 'https://picsum.photos/seed/photo-1599571234909-29ed5d1321d6/800/500', 3, 899.00, 1299.00, 3, '杭州', '西湖泛舟、灵隐寺、乌镇水乡', '详细行程见正文', '周末出行，注意高峰', '["https://picsum.photos/seed/photo-1599571234909-29ed5d1321d6/800/500","https://picsum.photos/seed/photo-1580587771525-78b9dba3b914/800/500"]', '周边,短途', 521, 1, 0, 1),
('张家界森林公园4日游', 'https://picsum.photos/seed/photo-1529921879218-f99546d2a38e/800/500', 1, 2199.00, 2699.00, 4, '张家界', '张家界国家森林公园、天门山、玻璃栈道', '详细行程见正文', '山区温差大，带外套', '["https://picsum.photos/seed/photo-1529921879218-f99546d2a38e/800/500","https://picsum.photos/seed/photo-1506905925346-21bda4d32df4/800/500"]', '热门', 234, 1, 1, 0),
('西藏拉萨林芝8日游', 'https://picsum.photos/seed/photo-1516026672322-bc52d61a55d5/800/500', 1, 5999.00, 6999.00, 8, '西藏', '布达拉宫、大昭寺、纳木错、林芝桃花', '详细行程见正文', '高原反应需注意，提前服用红景天', '["https://picsum.photos/seed/photo-1516026672322-bc52d61a55d5/800/500","https://picsum.photos/seed/photo-1559827266-dfddfae44e28/800/500"]', '推荐,深度', 89, 1, 0, 0);

INSERT INTO `article` (`title`, `cover_image`, `summary`, `content`, `type`, `status`, `view_count`) VALUES
('2024年国庆旅游出行提示', 'https://picsum.photos/seed/photo-1507525428034-b723cf961d3e/800/500', '国庆假期旅游安全与文明出行提示', '<h2>国庆旅游安全提示</h2><p>国庆假期即将来临，为保障广大游客出行安全，特发布以下提示：</p><p>1. 提前规划行程，避开高峰时段出行。</p><p>2. 注意天气变化，做好防寒保暖准备。</p><p>3. 保管好个人财物，谨防丢失被盗。</p><p>4. 遵守景区规定，文明游览观光。</p>', 'notice', 1, 1024),
('云南旅游最全攻略', 'https://picsum.photos/seed/photo-1528164344705-47542687000d/800/500', '云南旅游必去景点与美食推荐', '<h2>云南旅游攻略</h2><p>云南四季如春，是国内热门旅游目的地。以下为您整理云南最全旅游攻略：</p><h3>必去景点</h3><p>丽江古城、大理洱海、玉龙雪山、泸沽湖、香格里拉、西双版纳等。</p><h3>美食推荐</h3><p>过桥米线、汽锅鸡、野生菌火锅、丽江粑粑等。</p>', 'strategy', 1, 856),
('冬季出游注意事项', 'https://picsum.photos/seed/photo-1476514525535-07fb3b4ae5f1/800/500', '冬季旅游安全与保暖建议', '<h2>冬季出游注意事项</h2><p>冬季旅游需要注意以下事项：</p><p>1. 关注目的地天气，准备充足保暖衣物。</p><p>2. 冰雪路面注意防滑，选择防滑性能好的鞋子。</p><p>3. 自驾出行检查车辆状况，携带防滑链。</p><p>4. 泡温泉注意时间不宜过长。</p>', 'news', 1, 532);

INSERT INTO `banner` (`title`, `image_url`, `link_url`, `sort`, `status`) VALUES
('桂林山水', 'https://picsum.photos/seed/photo-1537531383496-f4749b88b230/1200/500', '/tour', 1, 1),
('三亚海岛', 'https://picsum.photos/seed/photo-1540202404-a2f29016b523/1200/500', '/tour', 2, 1),
('云南风光', 'https://picsum.photos/seed/photo-1528164344705-47542687000d/1200/500', '/tour', 3, 1);
