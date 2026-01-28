/*
 Target Server Type    : MySQL
 Target Server Version : 80000
 File Encoding         : 65001
*/

CREATE DATABASE IF NOT EXISTS `library_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `library_db`;

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL COMMENT '书名',
  `author` varchar(50) NOT NULL COMMENT '作者',
  `publisher` varchar(50) DEFAULT NULL COMMENT '出版社',
  `category` varchar(20) DEFAULT NULL COMMENT '分类',
  `inventory` int NOT NULL DEFAULT 0 COMMENT '库存',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `description` varchar(500) DEFAULT NULL COMMENT '简介',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `book_id` bigint NOT NULL COMMENT '图书ID',
  `borrow_time` datetime NOT NULL COMMENT '借阅时间',
  `return_time` datetime DEFAULT NULL COMMENT '归还时间',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态: 0未归还 1已归还',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 用户数据
INSERT INTO `user` (`username`, `password`, `role`, `phone`, `status`) VALUES 
('admin', '123456', 'ADMIN', '13800000000', 1),
('user1', '123456', 'USER', '13900000001', 1),
('user2', '123456', 'USER', '13900000002', 1);

-- 图书数据
INSERT INTO `book` (`title`, `author`, `publisher`, `category`, `inventory`, `price`, `description`) VALUES 
('小王子', '安托万德圣-埃克苏佩里', '人民文学出版社', '少儿类', 20, 28.00, '经典儿童文学'),
('哈利波特与魔法石', 'J.K.罗琳', '人民文学出版社', '少儿类', 15, 49.00, '奇幻文学经典'),
('艺术的故事', '贡布里希', '广西美术出版社', '艺术类', 8, 128.00, '世界艺术发展史'),
('中国美术史', '洪再新', '中国美术学院出版社', '艺术类', 10, 88.00, '中国美术发展历程'),
('教育心理学', '陈琦', '高等教育出版社', '教育类', 12, 55.00, '教育心理学基础理论与应用'),
('学习的本质', '安德烈焦尔当', '华东师范大学出版社', '教育类', 10, 38.00, '深度理解学习的科学原理'),
('人工智能时代', '吴军', '中信出版社', '科技类', 8, 65.00, 'AI技术对人类社会的深远影响'),
('云计算导论', '王珊', '高等教育出版社', '科技类', 10, 48.00, '云计算技术原理与应用'),
('断舍离', '山下英子', '广西科学技术出版社', '生活类', 15, 32.00, '通过整理物品获得人生轻盈感'),
('人间烟火气', '汪曾祺', '江苏凤凰文艺出版社', '生活类', 8, 42.00, '美食与生活的诗意表达'),
('原则', '瑞达利欧', '中信出版社', '经管类', 10, 78.00, '桥水基金创始人的人生和工作原则'),
('巴菲特致股东的信', '沃伦巴菲特', '机械工业出版社', '经管类', 12, 45.00, '投资大师的智慧分享'),
('人类简史', '尤瓦尔赫拉利', '中信出版社', '社科类', 8, 68.00, '从认知革命到科技革命的人类发展史'),
('乌合之众', '古斯塔夫勒庞', '中央编译出版社', '社科类', 15, 28.00, '群体心理学经典著作'),
('平凡的世界', '路遥', '人民文学出版社', '文学类', 12, 45.00, '中国当代现实主义文学经典'),
('围城', '钱钟书', '人民文学出版社', '文学类', 10, 32.00, '现代文学讽刺杰作'),
('平凡的世界', '路遥', '人民文学出版社', '文学类', 12, 45.00, '中国当代现实主义文学经典'),
('测试书籍', '测试作者', '测试出版社', '文学类', 5, 25.00, '测试描述'),
('小熊的奇妙森林之旅', '林小夏', '童趣出版社', '少儿类', 4, 28.00, '这是一本充满奇幻色彩的绘本，讲述小熊在森林里结识朋友、探索自然的冒险故事，画风温暖治愈，适合 3-6 岁儿童阅读。'),
('色彩的诗意', '陈丹青', '艺术与生活出版社', '艺术类', 0, 88.00, '本书通过解析古今中外经典画作，探讨色彩在艺术中的情感表达与美学逻辑，是艺术爱好者提升审美能力的入门读物。'),
('Java编程思想', 'Bruce Eckel', '机械工业出版社', '科技类', 11, 108.00, 'Java经典著作'),
('深入理解计算机系统', 'Randal E.Bryant', '机械工业出版社', '科技类', 5, 139.00, 'CSAPP'),
('三体', '刘慈欣', '重庆出版社', '科幻类', 3, 39.00, '中国科幻基石'),
('百年孤独', '加西亚·马尔克斯', '南海出版公司', '文学类', 7, 55.00, '魔幻现实主义'),
('活着', '余华', '作家出版社', '文学类', 15, 28.00, '人生哲理');

-- 借阅记录数据
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_time`, `return_time`, `status`) VALUES 
(2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL, 0),
(2, 3, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 1);
