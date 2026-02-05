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

-- Password '123456' -> $2a$10$mXCUdzq9eWs1sDyca3ddhOg3f6S5/6Qt7TiqmL/nBq6/Vz7DLA1Di
INSERT INTO `user` (`username`, `password`, `role`, `phone`, `status`) VALUES 
('admin', '123456', 'ADMIN', '13800000000', 1),
('user1', '123456', 'USER', '13900000001', 1),
('user2', '123456', 'USER', '13900000002', 1);

INSERT INTO `book` (`title`, `author`, `publisher`, `category`, `inventory`, `price`, `description`) VALUES 
('Java编程思想', 'Bruce Eckel', '机械工业出版社', '技术', 10, 108.00, 'Java经典著作'),
('深入理解计算机系统', 'Randal E.Bryant', '机械工业出版社', '技术', 5, 139.00, 'CSAPP'),
('三体', '刘慈欣', '重庆出版社', '科幻', 3, 39.00, '中国科幻基石'),
('百年孤独', '加西亚·马尔克斯', '南海出版公司', '文学', 8, 55.00, '魔幻现实主义'),
('活着', '余华', '作家出版社', '文学', 15, 28.00, '人生哲理');

INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_time`, `return_time`, `status`) VALUES 
(2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL, 0),
(2, 3, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 1);
