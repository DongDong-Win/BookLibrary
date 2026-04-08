/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50737
 Source Host           : localhost:3306
 Source Schema         : library_db

 Target Server Type    : MySQL
 Target Server Version : 50737
 File Encoding         : 65001

 Date: 08/04/2026 10:45:52
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for 收藏表
-- ----------------------------
DROP TABLE IF EXISTS `收藏表`;
CREATE TABLE `收藏表`  (
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户ID',
  `book_id` int(11) NULL DEFAULT NULL COMMENT '图书ID',
  `create_time` date NULL DEFAULT NULL COMMENT '收藏时间',
  `favorite_id` int(11) NOT NULL COMMENT '收藏记录ID',
  `id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收藏图书表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of 收藏表
-- ----------------------------
INSERT INTO `收藏表` VALUES (1, 1, '2026-02-02', 1, 0);

-- ----------------------------
-- Table structure for book
-- ----------------------------
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '书名',
  `author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '作者',
  `publisher` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出版社',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类',
  `inventory` int(11) NOT NULL DEFAULT 0 COMMENT '库存',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 46 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '图书表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of book
-- ----------------------------
INSERT INTO `book` VALUES (1, 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '文学类', 11, 108.00, 'Java经典著作', '2026-01-20 17:27:12');
INSERT INTO `book` VALUES (2, '深入理解计算机系统', 'Randal E.Bryant', '机械工业出版社', '社科类', 5, 139.00, 'CSAPP', '2026-01-20 17:27:12');
INSERT INTO `book` VALUES (3, '三体', '刘慈欣', '重庆出版社', '经管类', 3, 39.00, '中国科幻基石', '2026-01-20 17:27:12');
INSERT INTO `book` VALUES (4, '百年孤独', '加西亚·马尔克斯', '南海出版公司', '生活类', 8, 55.00, '魔幻现实主义', '2026-01-20 17:27:12');
INSERT INTO `book` VALUES (5, '活着', '余华', '作家出版社', '科技类', 15, 28.00, '人生哲理', '2026-01-20 17:27:12');
INSERT INTO `book` VALUES (6, '高效学习方法论', '李知行', '教育科学出版社', '教育类', 5, 0.40, '结合脑科学与心理学原理，总结出一套可落地的高效学习技巧，涵盖时间管理、记忆方法、思维训练等内容，适合学生与职场人士。', '2026-01-22 16:35:34');
INSERT INTO `book` VALUES (7, '色彩的诗意', '陈丹青', '艺术与生活出版社', '艺术类', 0, 0.30, '本书通过解析古今中外经典画作，探讨色彩在艺术中的情感表达与美学逻辑，是艺术爱好者提升审美能力的入门读物。', '2026-01-22 16:35:49');
INSERT INTO `book` VALUES (8, '小熊的奇妙森林之旅', '林小夏', '童趣出版社', '少儿类', 4, 0.40, '这是一本充满奇幻色彩的绘本，讲述小熊在森林里结识朋友、探索自然的冒险故事，画风温暖治愈，适合 3-6 岁儿童阅读。', '2026-01-22 16:36:00');
INSERT INTO `book` VALUES (28, '测试书籍', '测试作者', '测试出版社', '文学类', 5, 25.00, '测试描述', '2026-01-28 15:46:55');
INSERT INTO `book` VALUES (29, '平凡的世界', '路遥', '人民文学出版社', '文学类', 12, 45.00, '中国当代现实主义文学经典', '2026-01-28 15:47:27');
INSERT INTO `book` VALUES (30, '平凡的世界', '路遥', '人民文学出版社', '文学类', 12, 45.00, '中国当代现实主义文学经典', '2026-01-28 15:47:51');
INSERT INTO `book` VALUES (31, '围城', '钱钟书', '人民文学出版社', '文学类', 10, 32.00, '现代文学讽刺杰作', '2026-01-28 15:47:51');
INSERT INTO `book` VALUES (32, '人类简史', '尤瓦尔赫拉利', '中信出版社', '社科类', 8, 68.00, '从认知革命到科技革命的人类发展史', '2026-01-28 15:48:12');
INSERT INTO `book` VALUES (33, '乌合之众', '古斯塔夫勒庞', '中央编译出版社', '社科类', 15, 28.00, '群体心理学经典著作', '2026-01-28 15:48:12');
INSERT INTO `book` VALUES (34, '原则', '瑞达利欧', '中信出版社', '经管类', 10, 78.00, '桥水基金创始人的人生和工作原则', '2026-01-28 15:48:44');
INSERT INTO `book` VALUES (35, '巴菲特致股东的信', '沃伦巴菲特', '机械工业出版社', '经管类', 12, 45.00, '投资大师的智慧分享', '2026-01-28 15:48:44');
INSERT INTO `book` VALUES (36, '断舍离', '山下英子', '广西科学技术出版社', '生活类', 15, 32.00, '通过整理物品获得人生轻盈感', '2026-01-28 15:49:13');
INSERT INTO `book` VALUES (37, '人间烟火气', '汪曾祺', '江苏凤凰文艺出版社', '生活类', 8, 42.00, '美食与生活的诗意表达', '2026-01-28 15:49:13');
INSERT INTO `book` VALUES (38, '人工智能时代', '吴军', '中信出版社', '科技类', 8, 65.00, 'AI技术对人类社会的深远影响', '2026-01-28 15:49:39');
INSERT INTO `book` VALUES (39, '云计算导论', '王珊', '高等教育出版社', '科技类', 10, 48.00, '云计算技术原理与应用', '2026-01-28 15:49:39');
INSERT INTO `book` VALUES (40, '教育心理学', '陈琦', '高等教育出版社', '教育类', 12, 55.00, '教育心理学基础理论与应用', '2026-01-28 15:50:04');
INSERT INTO `book` VALUES (41, '学习的本质', '安德烈焦尔当', '华东师范大学出版社', '教育类', 9, 38.00, '深度理解学习的科学原理', '2026-01-28 15:50:04');
INSERT INTO `book` VALUES (42, '艺术的故事', '贡布里希', '广西美术出版社', '艺术类', 7, 128.00, '世界艺术发展史', '2026-01-28 15:50:30');
INSERT INTO `book` VALUES (43, '中国美术史', '洪再新', '中国美术学院出版社', '艺术类', 10, 88.00, '中国美术发展历程', '2026-01-28 15:50:30');
INSERT INTO `book` VALUES (44, '小王子', '安托万德圣-埃克苏佩里', '人民文学出版社', '少儿类', 19, 28.00, '经典儿童文学', '2026-01-28 15:50:58');
INSERT INTO `book` VALUES (45, '哈利波特与魔法石', 'J.K.罗琳', '人民文学出版社', '少儿类', 14, 49.00, '奇幻文学经典', '2026-01-28 15:50:58');

-- ----------------------------
-- Table structure for borrow_record
-- ----------------------------
DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `book_id` bigint(20) NOT NULL COMMENT '图书ID',
  `borrow_time` datetime NOT NULL COMMENT '借阅时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '归还时间',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '状态: 0未归还 1已归还',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_book_id`(`book_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '借阅记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of borrow_record
-- ----------------------------
INSERT INTO `borrow_record` VALUES (1, 2, 1, '2025-10-01 17:27:12', '2026-01-22 22:01:28', 1);
INSERT INTO `borrow_record` VALUES (2, 2, 3, '2026-01-10 17:27:12', '2026-01-18 17:27:12', 1);
INSERT INTO `borrow_record` VALUES (3, 2, 4, '2026-01-13 22:01:19', '2026-02-20 14:37:11', 1);
INSERT INTO `borrow_record` VALUES (4, 2, 3, '2026-01-22 22:15:32', '2026-01-26 00:49:54', 1);
INSERT INTO `borrow_record` VALUES (5, 2, 7, '2026-01-26 13:14:46', '2026-02-06 13:51:44', 0);
INSERT INTO `borrow_record` VALUES (6, 2, 44, '2026-02-03 18:04:44', '2026-02-06 13:51:46', 0);
INSERT INTO `borrow_record` VALUES (7, 2, 45, '2026-02-03 18:04:46', '2026-02-06 13:51:48', 0);
INSERT INTO `borrow_record` VALUES (8, 2, 42, '2010-02-03 18:04:47', '2026-02-06 13:51:50', 0);
INSERT INTO `borrow_record` VALUES (9, 2, 41, '2026-02-20 14:51:25', NULL, 0);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` int(11) NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `create_time` date NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '123456', 'ADMIN', '13800000000', 1, '123456@qq.com', '2026-02-06');
INSERT INTO `user` VALUES (2, 'user1', '123456', 'USER', '18059732680', 1, '1941446236@qq.com', '2026-02-06');
INSERT INTO `user` VALUES (3, 'user2', '123456', 'USER', '13900000002', 1, '123456@qq.com', '2026-02-06');
INSERT INTO `user` VALUES (4, 'admin2', '123456', 'ADMIN', '18000000000', 0, '123456@qq.com', '2026-02-06');
INSERT INTO `user` VALUES (5, '123', '123456', 'USER', '18000000000', 1, '123456@qq.com', '2026-02-06');
INSERT INTO `user` VALUES (6, 'test1', '123456', 'USER', '18000000000', 1, '123456@qq.com', '2026-02-14');
INSERT INTO `user` VALUES (7, 'test2', '123456', 'USER', '18000000000', 1, NULL, '2026-02-14');

SET FOREIGN_KEY_CHECKS = 1;
