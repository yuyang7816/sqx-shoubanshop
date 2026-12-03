/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80409
 Source Host           : localhost:3306
 Source Schema         : shoubanshangcheng

 Target Server Type    : MySQL
 Target Server Version : 80409
 File Encoding         : 65001

 Date: 23/11/2026 14:58:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '地址id',
  `consignee` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收货人',
  `create_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '详细地址',
  `mobile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '电话',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `is_default` int(0) NULL DEFAULT NULL COMMENT '是否默认地址',
  `provinces` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '省市区',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 144 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of address
-- ----------------------------

-- ----------------------------
-- Table structure for adverti
-- ----------------------------
DROP TABLE IF EXISTS `adverti`;
CREATE TABLE `adverti`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '广告id',
  `create_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片路径',
  `link_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '页面路由',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '广告' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of adverti
-- ----------------------------
INSERT INTO `adverti` VALUES (1, '2023-10-25 13:32:46', 'https://ysx.xianmxkj.com/file/uploadPath/2023/10/25/27c0c47503d0b557138ec79888683d19.png', '/pages/index/mian');

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `android_wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `create_at` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `des` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `ios_version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `ios_wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `method` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `version` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'app升级' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of app
-- ----------------------------
INSERT INTO `app` VALUES (5, 'https://www.pgyer.com/hb2v', '2020-07-20 18:35:00', '升级', NULL, '', 'false', '1.1', 'https://www.pgyer.com/hb2v');
INSERT INTO `app` VALUES (6, '6', '2023-07-18 10:19:35', '6', '6', '6', 'false', '6', '6rrr66');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `image_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图片地址',
  `classify` int(0) NULL DEFAULT NULL COMMENT '分类1banner图 2金刚区分类 9境外banner',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '跳转地址 ',
  `sort` int(0) NULL DEFAULT NULL COMMENT '顺序',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '描述',
  `state` int(0) NULL DEFAULT NULL COMMENT '状态1正常 2隐藏',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'banner' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (47, '首页轮播1', 'https://tu.mianyazuju.com/2026/07/22/0a0791fc-9b61-416c-bbb7-613ff668409d.png', 1, '', 100, NULL, 1, '2026-07-21 21:17:35', '2026-07-22 16:06:31');
INSERT INTO `banner` VALUES (49, '商城', 'https://tu.mianyazuju.com/2026/07/22/4eebf297-4b93-496f-b336-149c73ef5dcb.png', 2, '/pages/Mall/index', 100, NULL, 1, '2026-07-21 21:17:35', '2026-07-22 16:07:24');
INSERT INTO `banner` VALUES (50, 'PLUS赏', 'https://tu.mianyazuju.com/2026/07/23/c6cf2bf5-33c7-4f0b-9e50-12e34568477a.png', 2, '/pages/index/plus', 90, NULL, 1, '2026-07-21 21:17:35', '2026-07-23 13:48:47');
INSERT INTO `banner` VALUES (51, '一番赏', 'https://tu.mianyazuju.com/2026/07/23/fc449c00-17fa-40cb-9f65-1f5fcb1899a0.png', 2, '/my/gift/FanPrize', 80, NULL, 1, '2026-07-21 21:17:35', '2026-07-23 13:48:54');
INSERT INTO `banner` VALUES (52, '福利中心', 'https://tu.mianyazuju.com/2026/07/23/6ec53111-b695-4fc9-b196-8d7b54bcd3df.png', 2, '/pages/index/welfare', 70, NULL, 1, '2026-07-21 21:17:35', '2026-07-23 13:48:59');
INSERT INTO `banner` VALUES (53, '我的赏袋', 'https://tu.mianyazuju.com/2026/07/23/5117b05d-efe5-4bdc-9991-5db3076aefb2.png', 2, '/my/gift/Cabinet', 60, NULL, 1, '2026-07-21 21:17:35', '2026-07-23 13:49:04');
INSERT INTO `banner` VALUES (54, '官方交流群', 'https://tu.mianyazuju.com/2026/07/23/93d4a98b-3c39-4021-8334-efca00925c7b.png', 3, '', 100, NULL, 1, '2026-07-21 21:17:35', '2026-07-23 13:49:15');
INSERT INTO `banner` VALUES (55, '好友相约', 'https://tu.mianyazuju.com/2026/07/23/94f09e7c-a449-4cc4-a45e-384503019ac2.png', 4, '/pages/my/invitationUser', 100, NULL, 1, '2026-07-21 21:17:35', '2026-08-25 13:45:31');
INSERT INTO `banner` VALUES (56, '新人攻略', 'https://tu.mianyazuju.com/2026/07/23/16d056f7-1db8-45ea-ad1f-7ac9315a497c.png', 4, '/pages/index/guide', 90, NULL, 1, '2026-07-21 21:17:35', '2026-08-25 13:45:40');

-- ----------------------------
-- Table structure for banner_tour
-- ----------------------------
DROP TABLE IF EXISTS `banner_tour`;
CREATE TABLE `banner_tour`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `banner_id` bigint(0) NOT NULL COMMENT 'banner id',
  `tour_id` bigint(0) NULL DEFAULT NULL COMMENT '旅游ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner_tour
-- ----------------------------
INSERT INTO `banner_tour` VALUES (1, 5, 26);
INSERT INTO `banner_tour` VALUES (2, 5, 27);
INSERT INTO `banner_tour` VALUES (5, 5, 41);
INSERT INTO `banner_tour` VALUES (6, 4, 26);
INSERT INTO `banner_tour` VALUES (7, 4, 27);

-- ----------------------------
-- Table structure for breach_policy
-- ----------------------------
DROP TABLE IF EXISTS `breach_policy`;
CREATE TABLE `breach_policy`  (
  `id` bigint(0) NOT NULL COMMENT 'id',
  `days` int(0) NOT NULL COMMENT '天数',
  `times` time(0) NOT NULL COMMENT '时间',
  `rule` tinyint(1) NULL DEFAULT NULL COMMENT '1=之前 2=之后',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '违约金(0.1=10%)',
  `type` tinyint(1) NULL DEFAULT NULL COMMENT '1=用户 2=商家',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '违约规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of breach_policy
-- ----------------------------
INSERT INTO `breach_policy` VALUES (1, 7, '00:00:00', 1, 0.30, 1, '2025-12-18 16:13:15', NULL);
INSERT INTO `breach_policy` VALUES (2, 4, '00:00:00', 1, 0.60, 1, '2025-12-18 16:14:04', NULL);
INSERT INTO `breach_policy` VALUES (3, 1, '00:00:00', 1, 0.80, 1, '2025-12-18 16:14:26', NULL);
INSERT INTO `breach_policy` VALUES (4, 1, '00:00:00', 2, 1.00, 1, '2025-12-18 16:14:47', NULL);
INSERT INTO `breach_policy` VALUES (5, 7, '00:00:00', 1, 0.10, 2, '2025-12-18 16:15:30', '2026-01-06 16:47:44');
INSERT INTO `breach_policy` VALUES (6, 4, '00:00:00', 1, 0.20, 2, '2025-12-18 16:15:46', '2026-01-06 16:47:36');
INSERT INTO `breach_policy` VALUES (7, 1, '00:00:00', 1, 0.30, 2, '2025-12-18 16:16:03', '2026-01-06 16:47:29');
INSERT INTO `breach_policy` VALUES (8, 1, '00:00:00', 2, 0.40, 2, '2025-12-18 16:16:25', '2026-01-06 16:47:21');

-- ----------------------------
-- Table structure for cancel_account
-- ----------------------------
DROP TABLE IF EXISTS `cancel_account`;
CREATE TABLE `cancel_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `status` int(0) NOT NULL COMMENT '状态: 1申请中 2已注销 3撤销申请',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户注销申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cancel_account
-- ----------------------------

-- ----------------------------
-- Table structure for cash_out
-- ----------------------------
DROP TABLE IF EXISTS `cash_out`;
CREATE TABLE `cash_out`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '申请提现id',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '提现金额',
  `out_flag` int(0) NULL DEFAULT NULL COMMENT '是否转账',
  `out_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账时间',
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `state` int(0) NULL DEFAULT NULL COMMENT '状态 0待转账 1成功 -1退款',
  `refund` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '退款原因',
  `classify` int(0) NULL DEFAULT NULL COMMENT '提现方式 1支付宝 2微信',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '申请时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cash_out
-- ----------------------------

-- ----------------------------
-- Table structure for cash_out_account
-- ----------------------------
DROP TABLE IF EXISTS `cash_out_account`;
CREATE TABLE `cash_out_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `type` tinyint(1) NULL DEFAULT NULL COMMENT '账户类型 1支付宝 2微信',
  `account_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户账号',
  `account_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户名称',
  `status` tinyint(1) NULL DEFAULT NULL COMMENT '状态 1启用 2禁用',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cash_out_account
-- ----------------------------

-- ----------------------------
-- Table structure for chat_content
-- ----------------------------
DROP TABLE IF EXISTS `chat_content`;
CREATE TABLE `chat_content`  (
  `chat_content_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天内容id',
  `chat_conversation_id` int(0) NULL DEFAULT NULL COMMENT '聊天会话id',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `message_type` int(0) NULL DEFAULT NULL COMMENT '类型 1文字 2图片 3语音',
  `width` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片宽度',
  `height` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片高度',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '发送用户id',
  `status` int(0) NULL DEFAULT NULL COMMENT '0未读 1已读',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '发送时间',
  `voice_length` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天内容' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_content
-- ----------------------------

-- ----------------------------
-- Table structure for chat_conversation
-- ----------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation`  (
  `chat_conversation_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天会话id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '发送用户id',
  `focused_user_id` int(0) NULL DEFAULT NULL COMMENT '接受用户id',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '状态',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `is_send_msg` int(0) NULL DEFAULT NULL,
  `is_wx_msg` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`chat_conversation_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_conversation
-- ----------------------------

-- ----------------------------
-- Table structure for chats
-- ----------------------------
DROP TABLE IF EXISTS `chats`;
CREATE TABLE `chats`  (
  `chat_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '会话id',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `user_count` int(0) NULL DEFAULT 0 COMMENT '用户未读条数',
  `user_count2` int(0) NULL DEFAULT 0 COMMENT '好友未读条数',
  `user_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户头像',
  `user_head2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '好友头像',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(0) NULL DEFAULT NULL COMMENT '好友id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户昵称',
  `user_name2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '好友昵称',
  `store_count` int(0) NULL DEFAULT 0 COMMENT '后台未读条数',
  `store_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '后台头像',
  `store_id` bigint(0) NULL DEFAULT NULL COMMENT '总后台id(总后台传0',
  `store_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '商户昵称',
  PRIMARY KEY (`chat_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats
-- ----------------------------

-- ----------------------------
-- Table structure for chats_content
-- ----------------------------
DROP TABLE IF EXISTS `chats_content`;
CREATE TABLE `chats_content`  (
  `chat_content_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '会话内容id',
  `chat_id` bigint(0) NULL DEFAULT NULL COMMENT '会话Id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '聊天内容',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `send_type` bigint(0) NULL DEFAULT NULL COMMENT '消息来源（1用户消息 2好友消息）',
  `status` int(0) NULL DEFAULT 1 COMMENT '是否已读(1未读 2已读)',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型（1文字 2图片 3链接）',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(0) NULL DEFAULT NULL COMMENT '好友id',
  `store_id` bigint(0) NULL DEFAULT NULL COMMENT '后台id（总后台传0）',
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话内容' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats_content
-- ----------------------------

-- ----------------------------
-- Table structure for common_info
-- ----------------------------
DROP TABLE IF EXISTS `common_info`;
CREATE TABLE `common_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '配置文件id',
  `create_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `max` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `min` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '配置文件名称',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '值',
  `condition_from` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 895 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of common_info
-- ----------------------------
INSERT INTO `common_info` VALUES (1, '2023-07-18 09:40:54', NULL, '客服二维码', 1, '', 'xitong');
INSERT INTO `common_info` VALUES (2, '2020-02-21 21:17:17', NULL, '公众号二维码', 2, '', 'xitong');
INSERT INTO `common_info` VALUES (6, '2020-07-09 17:59:45', NULL, '微信公众号APPID	', 5, '', 'weixin');
INSERT INTO `common_info` VALUES (7, '2021-03-15 21:16:30', NULL, '短信签名', 6, '', 'duanxin');
INSERT INTO `common_info` VALUES (16, '2020-02-25 20:43:38', NULL, '微信公众号秘钥	', 21, '', 'weixin');
INSERT INTO `common_info` VALUES (17, '2020-02-25 20:43:59', NULL, '公众号Token', 16, '', 'weixin');
INSERT INTO `common_info` VALUES (18, '2020-02-25 20:44:15', NULL, '公众号EncodingAESKey	', 17, '', 'weixin');
INSERT INTO `common_info` VALUES (20, '2023-07-17 15:26:13', NULL, '后台管理平台域名配置	', 20, '', 'xitong');
INSERT INTO `common_info` VALUES (21, '2023-07-07 13:32:18', NULL, 'h5服务域名配置	', 19, '', 'xitong');
INSERT INTO `common_info` VALUES (22, '2020-07-27 15:17:00', NULL, '短信服务商（1 腾讯云  2阿里云  3短信宝）', 79, '', 'duanxin');
INSERT INTO `common_info` VALUES (23, '2026-03-26 17:52:50', NULL, '后台服务名称 后台管理', 12, '', 'xitong');
INSERT INTO `common_info` VALUES (27, '2020-03-09 20:46:10', NULL, '通用APP下载地址	', 25, '', 'xitong');
INSERT INTO `common_info` VALUES (33, '2021-03-15 21:19:27', NULL, '腾讯云短信clientId	', 31, '', 'duanxin');
INSERT INTO `common_info` VALUES (34, '2020-03-28 00:47:00', NULL, '腾讯云短信clientSecret	', 32, '', 'duanxin');
INSERT INTO `common_info` VALUES (44, '2022-03-10 20:38:21', NULL, '客服微信号', 44, '', 'xitong');
INSERT INTO `common_info` VALUES (47, '2022-01-22 20:52:42', NULL, '微信小程序APPID', 45, '', 'weixin');
INSERT INTO `common_info` VALUES (48, '2022-01-22 20:52:48', NULL, '微信小程序秘钥', 46, '', 'weixin');
INSERT INTO `common_info` VALUES (51, '2020-03-29 00:21:00', NULL, '分享安卓下载地址', 49, '', 'xitong');
INSERT INTO `common_info` VALUES (52, '2020-03-29 00:21:00', NULL, '分享苹果下载地址', 50, '', 'xitong');
INSERT INTO `common_info` VALUES (58, '2020-03-29 00:21:00', NULL, '开启微信登录', 53, '', 'kaiguan');
INSERT INTO `common_info` VALUES (69, '2020-06-04 16:34:00', NULL, 'APP消息推送PushAppKey', 60, '', 'push');
INSERT INTO `common_info` VALUES (70, '2020-06-04 16:34:00', NULL, 'APP消息推送PushAppId', 61, '', 'push');
INSERT INTO `common_info` VALUES (71, '2020-06-04 16:34:00', NULL, 'APP消息推送PushMasterSecret', 62, '', 'push');
INSERT INTO `common_info` VALUES (72, '2020-06-04 16:34:00', NULL, '企业支付宝APPID', 63, '', 'zhifubao');
INSERT INTO `common_info` VALUES (73, '2020-06-04 16:34:00', NULL, '企业支付宝公钥', 64, '', 'zhifubaos');
INSERT INTO `common_info` VALUES (74, '2020-06-04 16:34:00', NULL, '企业支付宝商户秘钥', 65, '', 'zhifubao');
INSERT INTO `common_info` VALUES (77, '2021-03-15 21:22:30', NULL, '文件上传阿里云Endpoint', 68, '', 'oss');
INSERT INTO `common_info` VALUES (78, '2021-03-15 21:22:38', NULL, '文件上传阿里云账号accessKeyId', 69, '', 'oss');
INSERT INTO `common_info` VALUES (79, '2021-03-15 21:22:46', NULL, '文件上传阿里云账号accessKeySecret', 70, '', 'oss');
INSERT INTO `common_info` VALUES (80, '2021-03-15 21:22:53', NULL, '文件上传阿里云Bucket名称', 71, '', 'oss');
INSERT INTO `common_info` VALUES (81, '2021-03-15 21:23:00', NULL, '文件上传阿里云Bucket域名', 72, '', 'oss');
INSERT INTO `common_info` VALUES (83, '2020-07-27 15:17:00', NULL, '微信APPappId', 74, '', 'weixin');
INSERT INTO `common_info` VALUES (84, '2020-07-27 15:17:00', NULL, '微信商户key', 75, '', 'weixins');
INSERT INTO `common_info` VALUES (85, '2020-07-27 15:17:00', NULL, '微信商户号mchId', 76, '', 'weixin');
INSERT INTO `common_info` VALUES (96, '2020-07-27 15:17:00', NULL, '阿里云登陆或注册模板code（开启阿里云短信必须配置）', 80, '', 'duanxin');
INSERT INTO `common_info` VALUES (97, '2020-07-27 15:17:00', NULL, '阿里云找回密码模板code（开启阿里云短信必须配置）', 81, '', 'duanxin');
INSERT INTO `common_info` VALUES (98, '2020-07-27 15:17:00', NULL, '阿里云绑定手机号模板code（开启阿里云短信必须配置）', 82, '', 'duanxin');
INSERT INTO `common_info` VALUES (99, '2020-07-27 15:17:00', NULL, '阿里云短信accessKeyId', 83, '', 'duanxin');
INSERT INTO `common_info` VALUES (100, '2020-07-27 15:17:00', NULL, '阿里云短信accessSecret', 84, '', 'duanxin');
INSERT INTO `common_info` VALUES (102, '2022-04-21 19:40:07', NULL, '转账方式 1支付宝证书  2支付宝秘钥 3手动', 98, '', 'zhifubao');
INSERT INTO `common_info` VALUES (108, '2023-07-14 16:40:21', NULL, '公众号是否自动登录', 108, '', 'kaiguans');
INSERT INTO `common_info` VALUES (118, '2020-07-27 15:17:00', NULL, '邀请推广内容', 101, '', 'xitongs');
INSERT INTO `common_info` VALUES (120, '2020-07-27 15:17:00', NULL, '邀请微信分享内容', 103, '', 'xitongs');
INSERT INTO `common_info` VALUES (130, '2020-11-04 10:31:40', NULL, '提现最低额度', 112, '', 'fuwufei');
INSERT INTO `common_info` VALUES (134, '2023-07-07 15:28:39', NULL, '海报邀请语', 116, '', 'xitong');
INSERT INTO `common_info` VALUES (154, '2023-07-18 10:03:34', NULL, '是否开启APP微信分享', 136, '', 'kaiguan');
INSERT INTO `common_info` VALUES (159, '2021-11-02 14:53:27', NULL, 'H5推广是否分享APP下载页面', 141, '', 'kaiguan');
INSERT INTO `common_info` VALUES (170, '2022-03-17 18:03:01', NULL, '提现手续费（用户提现时候的手续费，可以作为平台服务费使用，设置0.3就是百分之30，举例提现100服务费30，到账70）', 152, '', 'fuwufei');
INSERT INTO `common_info` VALUES (171, '2021-09-06 16:19:51', NULL, '最高提现金额', 153, '', 'fuwufei');
INSERT INTO `common_info` VALUES (182, '2022-03-20 15:06:28', NULL, '短信宝用户名', 164, '', 'duanxin');
INSERT INTO `common_info` VALUES (183, '2022-03-20 15:06:40', NULL, '短信宝密码', 165, '', 'duanxin');
INSERT INTO `common_info` VALUES (200, '2021-07-19 11:32:12', NULL, '帮助中心', 175, '', 'xieyi');
INSERT INTO `common_info` VALUES (201, '2022-04-18 14:05:03', NULL, '隐私政策', 176, '', 'xieyi');
INSERT INTO `common_info` VALUES (202, '2021-08-14 19:09:54', NULL, '注册协议', 177, '', 'xieyi');
INSERT INTO `common_info` VALUES (203, '2021-08-14 19:09:54', NULL, '关于我们', 187, '', 'xieyi');
INSERT INTO `common_info` VALUES (204, '2023-07-18 09:36:04', NULL, '登录是否获取手机号', 188, '', 'kaiguan');
INSERT INTO `common_info` VALUES (217, '2020-07-27 15:17:00', NULL, '腾讯地图key', 217, '', 'xitong');
INSERT INTO `common_info` VALUES (234, '2020-11-04 10:31:40', NULL, '上传方式 1阿里云oss  2本地', 234, '', 'oss');
INSERT INTO `common_info` VALUES (236, '2020-11-04 10:31:40', NULL, '退款微信通知', 236, '', 'weixin');
INSERT INTO `common_info` VALUES (240, '2020-11-04 10:31:40', NULL, '微信消息通知模版', 240, '', 'weixin');
INSERT INTO `common_info` VALUES (241, '2020-11-04 10:31:40', NULL, '超时几分钟短信通知', 241, '', 'xitong');
INSERT INTO `common_info` VALUES (242, '2020-11-04 10:31:40', NULL, '几条未读短信通知', 242, '', 'xitong');
INSERT INTO `common_info` VALUES (243, '2020-11-04 10:31:40', NULL, '是否开启微信提现', 243, '', 'kaiguan');
INSERT INTO `common_info` VALUES (244, '2021-12-22 10:11:36', NULL, '微信提现方式 1自动 2手动', 244, '', 'xitong');
INSERT INTO `common_info` VALUES (245, '2020-11-04 10:31:40', NULL, '是否开启支付宝提现', 245, '', 'kaiguan');
INSERT INTO `common_info` VALUES (246, '2020-10-28 16:57:07', NULL, '微信证书地址', 201, '', 'weixin');
INSERT INTO `common_info` VALUES (257, '2020-11-04 10:31:40', NULL, '身份验证SecretID', 257, '', 'xitong');
INSERT INTO `common_info` VALUES (258, '2020-11-04 10:31:40', NULL, '身份验证SecretKey', 258, '', 'xitong');
INSERT INTO `common_info` VALUES (259, '2020-11-04 10:31:40', NULL, '身份验证实例ID', 259, '', 'xitong');
INSERT INTO `common_info` VALUES (262, '2022-05-26 21:31:52', NULL, '小程序是否上架', 262, '', 'kaiguan');
INSERT INTO `common_info` VALUES (276, '2023-07-13 16:32:33', NULL, '推广文案', 276, '', 'xitong');
INSERT INTO `common_info` VALUES (289, '2026-01-07 16:52:59', NULL, '推广图片', 289, '', 'image');
INSERT INTO `common_info` VALUES (290, '2023-07-10 10:32:30', NULL, '关键词过滤', 290, '', 'xitong');
INSERT INTO `common_info` VALUES (291, '2023-07-10 10:36:08', NULL, '聊天警告文字提醒', 291, '', 'xitong');
INSERT INTO `common_info` VALUES (292, '2023-07-10 17:31:30', NULL, '审核状态通知', 292, '', 'weixin');
INSERT INTO `common_info` VALUES (293, '2023-07-10 17:31:30', NULL, '用户注销协议', 293, '', 'xieyi');
INSERT INTO `common_info` VALUES (294, '2023-07-11 13:32:12', NULL, 'vip到期提醒', 294, '', 'weixin');
INSERT INTO `common_info` VALUES (295, '2023-07-11 13:32:12', NULL, 'vip到期提前几天提醒', 295, '', 'weixin');
INSERT INTO `common_info` VALUES (303, '2023-07-12 09:42:00', NULL, '是否开启分佣提成', 303, '', 'kaiguan');
INSERT INTO `common_info` VALUES (304, '2023-07-12 09:42:00', NULL, '佣金比例', 304, '', 'fuwufei');
INSERT INTO `common_info` VALUES (306, '2023-07-13 17:50:00', NULL, '新人赠送vip天数(0表示不赠送)', 306, '', 'xitong');
INSERT INTO `common_info` VALUES (309, '2023-07-17 15:23:54', NULL, '用户小程序名称配置', 309, '', 'xitong');
INSERT INTO `common_info` VALUES (414, '2023-07-26 16:27:15', NULL, '地图方式 1腾讯 2天地图', 414, '', 'xitong');
INSERT INTO `common_info` VALUES (415, '2023-07-26 16:27:15', NULL, '天地图key', 415, '', 'xitong');
INSERT INTO `common_info` VALUES (417, '2024-07-03 09:09:54', NULL, '会员充值协议', 417, '', 'xieyi');
INSERT INTO `common_info` VALUES (418, '2024-07-03 10:31:54', NULL, '使用服务规则', 418, '', 'xieyi');
INSERT INTO `common_info` VALUES (855, '2025-07-08 17:35:13', NULL, '短信平台 1腾讯云 2阿里云 3短信宝', 423, '', 'xitong');
INSERT INTO `common_info` VALUES (856, '2025-12-25 19:37:18', NULL, '积分兑换比例 100表示100积分兑换1元', 424, '', 'xitong');
INSERT INTO `common_info` VALUES (857, '2025-07-22 16:24:48', NULL, '是否开启审核', 850, '', 'xitong');
INSERT INTO `common_info` VALUES (858, '2025-08-07 09:50:11', NULL, '企业微信客服链接', 320, '', 'xitong');
INSERT INTO `common_info` VALUES (859, '2025-08-07 09:50:11', NULL, '企业微信客服appid', 321, '', 'xitong');
INSERT INTO `common_info` VALUES (860, '2025-11-18 16:47:32', NULL, '客服类型(1:电话，2:企业微信，3:客服二维码)', 322, '', 'xitong');
INSERT INTO `common_info` VALUES (861, '2025-08-07 09:50:11', NULL, '客服电话', 323, '', 'xitong');
INSERT INTO `common_info` VALUES (862, '2025-08-05 14:40:12', NULL, '支付宝appid', 425, '', 'pay');
INSERT INTO `common_info` VALUES (863, '2025-08-05 14:40:12', NULL, '支付宝公钥', 426, '', 'pay');
INSERT INTO `common_info` VALUES (864, '2025-08-05 14:40:12', NULL, '支付宝商户秘钥', 427, '', 'pay');
INSERT INTO `common_info` VALUES (865, '2025-08-05 14:40:12', NULL, '支付宝应用公钥证书路径', 428, '', 'pay');
INSERT INTO `common_info` VALUES (866, '2025-08-05 14:40:12', NULL, '支付宝公钥证书路径', 429, '', 'pay');
INSERT INTO `common_info` VALUES (867, '2025-08-05 14:40:12', NULL, '支付宝根证书路径', 430, '', 'pay');
INSERT INTO `common_info` VALUES (868, '2025-08-05 14:40:12', NULL, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 431, '', 'pay');
INSERT INTO `common_info` VALUES (869, '2025-08-05 14:40:12', NULL, '支付宝是否开启沙箱模式 1: 是 2: 否', 432, '', 'pay');
INSERT INTO `common_info` VALUES (870, '2026-01-07 15:58:53', NULL, '旅游服务协议', 433, '', 'xieyi');
INSERT INTO `common_info` VALUES (871, '2026-01-07 15:59:15', NULL, '货费用说明及报名须知', 434, '', 'xieyi');
INSERT INTO `common_info` VALUES (872, '2026-01-07 15:59:25', NULL, '中国公民国内旅游文明行为公约', 435, '', 'xieyi');
INSERT INTO `common_info` VALUES (873, '2025-08-18 11:00:18', NULL, '添加客服微信', 436, '', 'xitong');
INSERT INTO `common_info` VALUES (874, '2025-09-04 13:55:51', NULL, '微信登录是否获取手机号', 437, '', 'xitong');
INSERT INTO `common_info` VALUES (875, '2025-11-17 15:23:23', NULL, '官方邀请码', 438, '', 'xitong');
INSERT INTO `common_info` VALUES (876, '2025-11-26 13:46:23', NULL, '策划师微信二维码', 439, '', 'xitong');
INSERT INTO `common_info` VALUES (877, '2025-11-26 14:12:15', NULL, '个推appid', 440, '', 'xitong');
INSERT INTO `common_info` VALUES (878, '2025-11-26 14:12:46', NULL, '个推appkey', 441, '', 'xitong');
INSERT INTO `common_info` VALUES (879, '2025-11-26 14:13:14', NULL, '个推mastersecret', 442, '', 'xitong');
INSERT INTO `common_info` VALUES (881, '2025-12-12 18:07:55', NULL, '本地上传文件夹', 740, '', 'oss');
INSERT INTO `common_info` VALUES (882, '2025-12-23 15:59:02', NULL, '订单超时时间（单位: 分钟）', 445, '', 'xitong');
INSERT INTO `common_info` VALUES (883, '2026-01-08 16:47:41', NULL, '保证金', 446, '', 'xitong');
INSERT INTO `common_info` VALUES (884, '2025-12-19 13:25:43', NULL, '保证金缴纳规则', 447, '', 'xitong');
INSERT INTO `common_info` VALUES (885, '2025-12-19 13:26:06', NULL, '保证金退款规则', 448, '', 'xitong');
INSERT INTO `common_info` VALUES (886, '2025-12-19 13:49:28', NULL, '用户取消规则说明', 449, '', 'xitong');
INSERT INTO `common_info` VALUES (887, '2025-12-19 13:49:39', NULL, '企业取消规则说明', 450, '', 'xitong');
INSERT INTO `common_info` VALUES (888, '2025-12-29 14:26:44', NULL, '用户端是否展示企业入驻', 451, '', 'kaiguan');
INSERT INTO `common_info` VALUES (889, '2025-12-23 16:25:54', NULL, '结算延迟天数', 452, '', 'xitong');
INSERT INTO `common_info` VALUES (890, '2025-12-24 19:23:39', NULL, '用户注销协议', 453, '', 'xieyi');
INSERT INTO `common_info` VALUES (891, '2025-12-24 19:23:55', NULL, '会员开通协议', 454, '', 'xieyi');
INSERT INTO `common_info` VALUES (892, '2026-01-06 14:13:14', NULL, '微信公众号appid', 455, '', 'pay');
INSERT INTO `common_info` VALUES (893, '2026-01-06 14:13:31', NULL, '微信APP appid', 456, '', 'pay');
INSERT INTO `common_info` VALUES (894, '2026-01-13 18:03:23', NULL, '微信支付p12证书路径', 457, '', 'pay');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `opinion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '意见',
  `contact` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系方式',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '意见反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of feedback
-- ----------------------------

-- ----------------------------
-- Table structure for help_article
-- ----------------------------
DROP TABLE IF EXISTS `help_article`;
CREATE TABLE `help_article`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `category_id` bigint(0) NULL DEFAULT NULL COMMENT '分类id',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '内容',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '帮助中心文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_article
-- ----------------------------
INSERT INTO `help_article` VALUES (6, 1, '如何注册登录？', '<p>请查看文章详情话费卡数控刀具分即可大师傅</p>', 1, '2026-01-05 14:58:45', '2026-01-06 17:36:00');
INSERT INTO `help_article` VALUES (7, 2, 'asdf ', '333333333', 1, '2026-01-06 13:18:22', '2026-01-06 13:23:28');
INSERT INTO `help_article` VALUES (8, NULL, '11111111', 'kkk', 0, '2026-01-06 17:20:40', NULL);
INSERT INTO `help_article` VALUES (9, 2, '如何开通会员？', '<ol><li>ADHD卡上科技大厦；</li><li>是的科技科技圣诞快乐；</li><li>快乐就是抵抗力反对势力开始；对方的身份</li></ol>', 2, '2026-01-06 17:36:46', '2026-01-06 17:41:08');

-- ----------------------------
-- Table structure for help_category
-- ----------------------------
DROP TABLE IF EXISTS `help_category`;
CREATE TABLE `help_category`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `client_type` int(0) NULL DEFAULT NULL COMMENT '客户端类型 1: 用户端',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '帮助中心分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_category
-- ----------------------------
INSERT INTO `help_category` VALUES (1, '登录问题1', 1, 1, '2025-09-30 14:05:12', '2025-10-14 16:43:53');
INSERT INTO `help_category` VALUES (2, '会员问题1', 1, 2, '2025-09-30 14:05:27', '2025-10-14 16:44:03');

-- ----------------------------
-- Table structure for help_question
-- ----------------------------
DROP TABLE IF EXISTS `help_question`;
CREATE TABLE `help_question`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `category_id` bigint(0) NOT NULL COMMENT '分类ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `sort` int(0) NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '状态 1启用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_help_question_category`(`category_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助问题' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_question
-- ----------------------------

-- ----------------------------
-- Table structure for invite
-- ----------------------------
DROP TABLE IF EXISTS `invite`;
CREATE TABLE `invite`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '邀请者id',
  `invitee_user_id` int(0) NULL DEFAULT NULL COMMENT '被邀请者id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '收益',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `money_type` int(0) NULL DEFAULT NULL COMMENT '1会员2陪玩',
  `state` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '邀请信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite
-- ----------------------------

-- ----------------------------
-- Table structure for invite_money
-- ----------------------------
DROP TABLE IF EXISTS `invite_money`;
CREATE TABLE `invite_money`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '收益钱包id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `money_sum` decimal(10, 2) NULL DEFAULT NULL COMMENT '总获取收益',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '当前金额',
  `cash_out` decimal(10, 2) NULL DEFAULT NULL COMMENT '累计提现',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '收益钱包' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite_money
-- ----------------------------

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `create_at` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `image` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片',
  `is_see` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `send_state` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `send_time` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `state` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '1为公告2位用户反馈 3为投诉服务 4为投诉店铺 5为用户消息 6客服消息',
  `title` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '地址',
  `type` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `platform` int(0) NULL DEFAULT NULL COMMENT '来源',
  `user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `audit_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `status` int(0) NULL DEFAULT NULL,
  `by_user_id` int(0) NULL DEFAULT NULL,
  `platform_id` int(0) NULL DEFAULT NULL,
  `shop_id` int(0) NULL DEFAULT NULL COMMENT '店铺id',
  `data_id` int(0) NULL DEFAULT NULL COMMENT '服务id',
  `phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系方式',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_info
-- ----------------------------

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '消息内容',
  `image_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图片URL，逗号分隔',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '跳转链接',
  `type` tinyint(0) NOT NULL COMMENT '消息类型: 1=系统公告, 2=用户消息',
  `user_id` bigint(0) UNSIGNED NOT NULL COMMENT '接收用户ID',
  `data_id` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '关联数据ID（如服务ID、订单ID等）',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id_is_read`(`user_id`, `is_read`) USING BTREE COMMENT '用户消息状态查询索引',
  INDEX `idx_type_create_time`(`type`, `create_time`) USING BTREE COMMENT '按类型和时间查询索引',
  INDEX `idx_user_id_create_time`(`user_id`, `create_time`) USING BTREE COMMENT '用户消息时间线索引'
) ENGINE = InnoDB AUTO_INCREMENT = 80 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '消息信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------

-- ----------------------------
-- Table structure for pay_classify
-- ----------------------------
DROP TABLE IF EXISTS `pay_classify`;
CREATE TABLE `pay_classify`  (
  `pay_classify_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '充值分类id',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '售价',
  `give_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠送数量',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '水晶数量',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`pay_classify_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '充值分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_classify
-- ----------------------------

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '充值id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `platform` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付平台 1微信 2支付宝 3paypal 4stripe 5余额',
  `trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付类型 应用：APP 网页：WEB 小程序：JSAPI',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方平台支付流水号',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `business_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '业务类型',
  `state` tinyint(0) NULL DEFAULT NULL COMMENT '0待支付 1支付成功 2失败',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `extend` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '扩展字段',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 459 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户支付详情' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_details
-- ----------------------------

-- ----------------------------
-- Table structure for referral_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_commission`;
CREATE TABLE `referral_commission`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `order_id` bigint(0) NOT NULL COMMENT '订单id',
  `rate` decimal(10, 2) NOT NULL COMMENT '佣金比例',
  `amount` decimal(10, 2) NOT NULL COMMENT '佣金金额',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型 0: 提现 1: 订单佣金 2: 充值佣金',
  `direction` tinyint(0) NULL DEFAULT 1 COMMENT '资金流向: 1=收入, 2=支出',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易描述',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '佣金信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_commission
-- ----------------------------

-- ----------------------------
-- Table structure for referral_user_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_user_commission`;
CREATE TABLE `referral_user_commission`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `commission` decimal(10, 2) NOT NULL COMMENT '佣金',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户佣金' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_user_commission
-- ----------------------------

-- ----------------------------
-- Table structure for search
-- ----------------------------
DROP TABLE IF EXISTS `search`;
CREATE TABLE `search`  (
  `search_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '搜索id',
  `search_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '搜索名称',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `type` int(0) NULL DEFAULT NULL COMMENT '1服务 2店铺',
  PRIMARY KEY (`search_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '搜索' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of search
-- ----------------------------

-- ----------------------------
-- Table structure for sign_in_config
-- ----------------------------
DROP TABLE IF EXISTS `sign_in_config`;
CREATE TABLE `sign_in_config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `days` int(0) NULL DEFAULT NULL COMMENT '签到天数',
  `reward` int(0) NULL DEFAULT NULL COMMENT '签到奖励数',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '签到配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sign_in_config
-- ----------------------------

-- ----------------------------
-- Table structure for sign_in_record
-- ----------------------------
DROP TABLE IF EXISTS `sign_in_record`;
CREATE TABLE `sign_in_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '记录id',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `sign_time` date NULL DEFAULT NULL COMMENT '签到日期',
  `consecutive_days` int(0) NOT NULL COMMENT '用户连续签到天数',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 115 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '签到记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sign_in_record
-- ----------------------------

-- ----------------------------
-- Table structure for sms_template
-- ----------------------------
DROP TABLE IF EXISTS `sms_template`;
CREATE TABLE `sms_template`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `biz_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `template_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sms_template_biz_code`(`biz_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '短信模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sms_template
-- ----------------------------
INSERT INTO `sms_template` VALUES (1, 'register', NULL, '【%s】您的验证码是%s，10分钟内有效', '2026-07-17 11:11:13', '2026-07-17 11:11:13');
INSERT INTO `sms_template` VALUES (2, 'login', NULL, '【%s】您的验证码是%s，10分钟内有效', '2026-07-17 11:11:13', '2026-07-17 11:11:13');
INSERT INTO `sms_template` VALUES (3, 'forget', NULL, '【%s】您的验证码是%s，10分钟内有效', '2026-07-17 11:11:13', '2026-07-17 11:11:13');

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha`  (
  `uuid` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'uuid',
  `code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '验证码',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_captcha
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'key',
  `param_value` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'value',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `param_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '类型',
  `param_type_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '类型描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `param_key`(`param_key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1012 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'file_storage_type', '', 1, '文件存储类型：local=本地，ali=阿里云 OSS', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (2, 'file_local_upload_path', '', 1, '本地上传目录（file_storage_type=local 时使用）', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (3, 'sms_platform', '', 1, '短信平台 1:腾讯云 2: 阿里云 3: 短信宝', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (4, 'sms_smsbao_username', '', 1, '短信宝用户名', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (5, 'sms_smsbao_password', '', 1, '短信宝密码', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (6, 'sms_ali_access_key', '', 1, '阿里云短信accessKeyId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (7, 'sms_ali_access_secret', '', 1, '阿里云短信accessSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (8, 'sys_server_name', '', 1, '短信/邮件签名名称', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (9, 'sms_tencent_client_id', '', 1, '腾讯云短信clientId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (10, 'sms_tencent_client_secret', '', 1, '腾讯云短信clientSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (11, 'sys_h5_domain', '', 1, '用户端/H5 静态资源 CDN 域名（OSS，不含 context-path）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (12, 'sys_admin_domain', '', 1, '后台管理平台域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (18, 'pay_ali_appid', '', 1, '支付宝appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (19, 'pay_ali_public_key', '', 1, '支付宝公钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (20, 'pay_ali_private_key', '', 1, '支付宝商户秘钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (28, 'sys_wechat_app_appid', '', 1, '微信 App AppId（支付模块）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (29, 'pay_wechat_mch_key', '', 1, '微信支付商户密钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (30, 'pay_wechat_mch_id', '', 1, '微信支付商户号', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (31, 'sys_wechat_h5_appid', '', 1, '微信 H5/公众号 AppId（支付模块）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (32, 'sys_wechat_jsapi_appid', '', 1, '微信 JSAPI/小程序 AppId（支付模块）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (33, 'mail_host', '', 1, '邮箱服务器地址', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (34, 'mail_send_mail', '', 1, '发送信息邮箱', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (35, 'mail_port', '', 1, '邮箱端口号', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (36, 'mail_auth_code', '', 1, '邮箱授权码', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (39, 'file_bt_endpoint', '', 1, '宝塔上传地址', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (41, 'sys_domain', '', 1, '域名', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (46, 'pay_wx_h5_app_id', '', 1, '微信支付h5 appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (47, 'pay_wx_jsapi_app_id', '', 1, '微信支付jsapi appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (50, 'file_endpoint', '', 1, '阿里云 OSS Endpoint', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (51, 'file_bucket', '', 1, '阿里云 OSS Bucket', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (52, 'file_ali_oss_accessKeyId', '', 1, '阿里云 OSS AccessKeyId', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (53, 'file_ali_oss_secretAccessKey', '', 1, '阿里云 OSS SecretAccessKey', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (54, 'pay_ali_app_cert_path', '', 1, '支付宝应用公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (59, 'pay_ali_alipay_public_cert_path', '', 1, '支付宝公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (60, 'pay_ali_root_cert_path', '', 1, '支付宝根证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (61, 'pay_ali_mode', '', 1, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (62, 'pay_ali_sandbox', '', 1, '支付宝是否开启沙箱模式 1: 是 2: 否', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (63, 'map_type', '', 1, '地图类型 1: 腾讯地图 2：天地图 3：谷歌地图', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (64, 'google_map_key', '', 1, '谷歌地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (67, 'sys_wx_key_path', '', 1, '微信支付证书路径', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (68, 'sys_wechat_jsapi_secret', '', 1, '微信 JSAPI/小程序 Secret', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (69, 'sys_wechat_h5_secret', '', 1, '微信公众号秘钥', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (71, 'mall_freight_base', '', 1, '商城基础运费（元）', 'biz', '商城');
INSERT INTO `sys_config` VALUES (72, 'mall_freight_free_amount', '', 1, '商城包邮门槛（元）', 'biz', '商城');
INSERT INTO `sys_config` VALUES (73, 'cabinet_freight_base', '', 1, '赏袋发货基础运费（元）', 'biz', '赏袋');
INSERT INTO `sys_config` VALUES (74, 'cabinet_freight_free_count', '', 1, '赏袋包邮件数', 'biz', '赏袋');
INSERT INTO `sys_config` VALUES (75, 'prot_delivery', '', 1, '发货须知', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (76, 'prot_user', '', 1, '用户协议', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (77, 'prot_privacy', '', 1, '隐私政策', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (78, 'sys_about_me', '', 1, '关于我们', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (79, 'sys_customer_qrcode', '', 1, '客服二维码', 'content', '客服');
INSERT INTO `sys_config` VALUES (80, 'sys_customer_wx_number', '', 1, '客服微信号', 'content', '客服');
INSERT INTO `sys_config` VALUES (81, 'sys_invite_text', '', 1, '邀请分享文案', 'content', '邀请');
INSERT INTO `sys_config` VALUES (82, 'invite_register_reward', '', 1, '邀请注册奖励PLUS币', 'biz', '邀请');
INSERT INTO `sys_config` VALUES (83, 'draw_duplicate_timeout', '', 1, '重复赏品选择超时（秒）', 'biz', '抽奖');
INSERT INTO `sys_config` VALUES (84, 'sys_user_ma_appid', '', 1, '微信小程序AppId', 'sys', '微信');
INSERT INTO `sys_config` VALUES (85, 'sys_user_ma_secret', '', 1, '微信小程序Secret', 'sys', '微信');
INSERT INTO `sys_config` VALUES (86, 'sys_user_mp_appid', '', 1, '微信公众号AppId', 'sys', '微信');
INSERT INTO `sys_config` VALUES (87, 'sys_user_mp_secret', '', 1, '微信公众号Secret', 'sys', '微信');
INSERT INTO `sys_config` VALUES (820, 'invite_first_mall_order_reward', '', 1, '被邀请人首单商城订单后邀请人奖励 PLUS 币', 'biz', '邀请');
INSERT INTO `sys_config` VALUES (821, 'invite_plus_draw_reward', '', 1, '被邀请人 PLUS 赏抽奖后邀请人奖励 PLUS 币', 'biz', '邀请');
INSERT INTO `sys_config` VALUES (822, 'biz_referral_commission_rate', '', 1, '全局默认分销佣金比例（如 0.05=5%）', 'biz', '邀请');
INSERT INTO `sys_config` VALUES (823, 'sms_provider', '', 1, '短信平台：mock=本地联调，3=短信宝，2=阿里云，1=腾讯云', 'sys', '短信');
INSERT INTO `sys_config` VALUES (891, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (892, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (893, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (894, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (895, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (896, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (897, NULL, '', 0, NULL, NULL, NULL);
INSERT INTO `sys_config` VALUES (898, 'file_public_base_url', '', 1, '本地上传公网 HTTPS 前缀（file_storage_type=local 时使用，含 context-path）', 'sys', '文件');
INSERT INTO `sys_config` VALUES (899, 'file_cdn_domain', '', 1, 'OSS 静态 CDN 域名（file_storage_type=ali 时使用）', 'sys', '文件');
INSERT INTO `sys_config` VALUES (904, 'prot_plus_draw', '', 1, 'PLUS赏说明', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (905, 'prot_fan_draw', '', 1, '一番赏说明', 'content', '协议文案');
INSERT INTO `sys_config` VALUES (908, 'sys_customer_mode', '', 1, '客服模式：1企业微信 2电话 4微信二维码 5在线IM', 'content', '客服');
INSERT INTO `sys_config` VALUES (909, 'sys_customer_phone', '', 1, '客服电话（mode=2）', 'content', '客服');
INSERT INTO `sys_config` VALUES (910, 'sys_customer_corp_id', '', 1, '企业微信 corpId（mode=1）', 'content', '客服');
INSERT INTO `sys_config` VALUES (911, 'sys_customer_link', '', 1, '企业微信客服链接（mode=1）', 'content', '客服');
INSERT INTO `sys_config` VALUES (913, 'sys_invite_poster', '', 1, '邀请分享海报图', 'content', '邀请');
INSERT INTO `sys_config` VALUES (914, 'sys_invite_banner', '', 1, '邀请页顶部 Banner', 'content', '邀请');
INSERT INTO `sys_config` VALUES (916, 'aliyun_express_appcode', '', 1, '阿里云快递查询 AppCode，用于同步物流轨迹；未配置或查询失败时使用模拟轨迹', 'sys', '物流');
INSERT INTO `sys_config` VALUES (917, 'aliyun_express_api_url', '', 1, '阿里云快递查询接口地址，一般无需修改', 'sys', '物流');
INSERT INTO `sys_config` VALUES (918, 'sys_invite_subtitle', '', 1, '邀请页副标题/标签', 'content', '邀请');
INSERT INTO `sys_config` VALUES (919, 'sys_invite_title', '', 1, '邀请页主标题', 'content', '邀请');
INSERT INTO `sys_config` VALUES (920, 'sys_invite_intro', '', 1, '邀请页活动说明', 'content', '邀请');
INSERT INTO `sys_config` VALUES (921, 'sys_invite_invitee_reward', '', 1, '被邀请人福利说明', 'content', '邀请');
INSERT INTO `sys_config` VALUES (936, 'sys_customer_im_welcome', '', 1, '在线IM欢迎语（mode=5）', 'content', '客服');
INSERT INTO `sys_config` VALUES (992, 'sys_withdraw_max', '', 1, '单次最大提现金额（元）', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (993, 'sys_withdraw_min', '', 1, '单次最小提现金额（元）', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (994, 'sys_withdraw_rate', '', 1, '提现手续费率，例如 0.01 表示 1%', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (995, 'plus_coin_per_yuan', '', 1, '多少PLUS币抵扣1元', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (996, 'plus_coin_freight_max_ratio', '', 1, '发货运费PLUS币最多抵扣比例(0-1)，1=可全额抵扣', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (997, 'plus_coin_turntable_cost', '', 1, '兑换1次转盘所需PLUS币', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (998, 'plus_coin_turntable_daily_max', '', 1, '每日最多兑换转盘次数', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (999, 'plus_coin_draw_enabled', '', 1, '是否开启抽奖PLUS币抵扣(1开0关)', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1000, 'plus_coin_draw_max_coins', '', 1, '单笔抽奖最多抵扣PLUS币数量', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1001, 'plus_coin_draw_max_ratio', '', 1, '单笔抽奖PLUS币最多抵扣订单金额比例(0-1)', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1002, 'plus_coin_draw_daily_max', '', 1, '每日抽奖消耗PLUS币上限', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1003, 'plus_coin_milestone_1000_turntable', '', 1, '累计1000PLUS币奖励转盘次数(0=关闭)', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1004, 'plus_coin_milestone_5000_turntable', '', 1, '累计5000PLUS币奖励转盘次数(0=关闭)', 'biz', 'PLUS币');
INSERT INTO `sys_config` VALUES (1005, 'biz_referral_commission_rate_level2', '', 1, '二级分销佣金比例（如 0.02=2%）', 'biz', '邀请');
INSERT INTO `sys_config` VALUES (1006, 'sys_oa_oauth_enabled', '', 1, '公众号授权登录开关：1=开启 0=关闭', 'sys', '微信');
INSERT INTO `sys_config` VALUES (1007, 'sys_newbie_guide_banner', '', 1, '新人攻略页顶部 Banner', 'content', '首页');
INSERT INTO `sys_config` VALUES (1008, 'sys_newbie_guide_subtitle', '', 1, '新人攻略页标签', 'content', '首页');
INSERT INTO `sys_config` VALUES (1009, 'sys_newbie_guide_title', '', 1, '新人攻略页主标题', 'content', '首页');
INSERT INTO `sys_config` VALUES (1010, 'sys_newbie_guide_intro', '', 1, '新人攻略页简介', 'content', '首页');
INSERT INTO `sys_config` VALUES (1011, 'sys_newbie_guide_content', '', 1, '新人攻略页正文（富文本）', 'content', '首页');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典名称',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典类型',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典码',
  `value` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典值',
  `order_num` int(0) NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `del_flag` int(0) NULL DEFAULT 0 COMMENT '删除标记  -1：已删除  0：正常',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `type`(`type`, `code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, '首页位置1', 'index_position', 'first', '1', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (2, '首页位置2', 'index_position', 'second', '2', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (3, '首页位置3', 'index_position', 'third', '3', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (4, '首页位置4', 'index_position', 'fourth', '4', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (5, '首页位置5', 'index_position', 'fifth', '5', 0, NULL, 0);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '请求参数',
  `time` bigint(0) NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 327 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(0) NULL DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(0) NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 293 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '菜单管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, 0, '系统管理', NULL, NULL, 0, 'icon-system', 0);
INSERT INTO `sys_menu` VALUES (2, 1, '管理员管理', 'sys/user', 'sys:user:list', 1, 'icon-geren', 1);
INSERT INTO `sys_menu` VALUES (3, 2, '查看', NULL, 'sys:user:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (4, 2, '新增', NULL, 'sys:user:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (5, 2, '修改', NULL, 'sys:user:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (6, 2, '删除', NULL, 'sys:user:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (7, 2, '详情', NULL, 'sys:user:info', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (8, 1, '角色管理', 'sys/role', 'sys:role:list', 1, 'icon-role', 2);
INSERT INTO `sys_menu` VALUES (9, 8, '查看', NULL, 'sys:role:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (10, 8, '新增', NULL, 'sys:role:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (11, 8, '修改', NULL, 'sys:role:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (12, 8, '删除', NULL, 'sys:role:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (13, 8, '授权', NULL, 'sys:role:select', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (14, 1, '菜单管理', 'sys/menu', 'sys:menu:list', 1, 'icon-menu', 3);
INSERT INTO `sys_menu` VALUES (15, 14, '查看', NULL, 'sys:menu:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (16, 14, '新增', NULL, 'sys:menu:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (17, 14, '修改', NULL, 'sys:menu:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (18, 14, '删除', NULL, 'sys:menu:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (19, 1, '字典管理', 'sys/dict', 'sys:dict:list', 1, 'icon-fenleilist', 4);
INSERT INTO `sys_menu` VALUES (20, 19, '查看', NULL, 'sys:dict:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (21, 19, '新增', NULL, 'sys:dict:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (22, 19, '修改', NULL, 'sys:dict:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (23, 19, '删除', NULL, 'sys:dict:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (24, 1, '系统配置', 'sys/config', 'sys:config:list', 1, 'icon-peizhi', 5);
INSERT INTO `sys_menu` VALUES (25, 24, '查看', NULL, 'sys:config:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (26, 24, '新增', NULL, 'sys:config:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (27, 24, '修改', NULL, 'sys:config:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (28, 24, '删除', NULL, 'sys:config:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (29, 1, '操作日志', 'sys/log', 'sys:log:list', 1, 'icon-log', 6);
INSERT INTO `sys_menu` VALUES (30, 29, '查看', NULL, 'sys:log:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (31, 1, '权限管理', 'permission', 'sys:menu:list', 1, 'icon-shezhi', 7);
INSERT INTO `sys_menu` VALUES (100, 0, '商城管理', NULL, NULL, 0, 'icon-shangpin', 10);
INSERT INTO `sys_menu` VALUES (101, 100, '商品管理', 'mall/goods', 'mall:goods:list', 1, 'icon-shangpin', 1);
INSERT INTO `sys_menu` VALUES (102, 101, '查看', NULL, 'mall:goods:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (103, 101, '新增', NULL, 'mall:goods:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (104, 101, '修改', NULL, 'mall:goods:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (105, 101, '删除', NULL, 'mall:goods:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (106, 100, '订单管理', 'mall/order', 'mall:order:list', 1, 'icon-order', 2);
INSERT INTO `sys_menu` VALUES (107, 106, '查看', NULL, 'mall:order:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (108, 106, '详情', NULL, 'mall:order:info', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (109, 106, '发货', NULL, 'mall:order:ship', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (111, 106, '赏袋发货查看', NULL, 'mall:delivery:list', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (112, 106, '赏袋发货详情', NULL, 'mall:delivery:info', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (113, 106, '赏袋发货操作', NULL, 'mall:delivery:ship', 2, NULL, 6);
INSERT INTO `sys_menu` VALUES (116, 128, '会员配置', 'coupon', '', 1, 'svg:database.svg', 1);
INSERT INTO `sys_menu` VALUES (117, 116, '查看', '', 'coupon:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (118, 116, '添加', '', 'coupon:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (119, 116, '修改', '', 'coupon:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (120, 0, '抽奖管理', NULL, NULL, 0, 'icon-tubiao', 20);
INSERT INTO `sys_menu` VALUES (121, 120, 'PLUS赏套系', 'prize/plus', 'prize:plus:list', 1, 'icon-shangpin', 1);
INSERT INTO `sys_menu` VALUES (122, 121, '查看', NULL, 'prize:plus:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (123, 121, '新增', NULL, 'prize:plus:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (124, 121, '修改', NULL, 'prize:plus:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (125, 121, '删除', NULL, 'prize:plus:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (126, 120, '一番赏套系', 'prize/fan', 'prize:fan:list', 1, 'icon-shangpin', 2);
INSERT INTO `sys_menu` VALUES (127, 126, '查看', NULL, 'prize:fan:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (128, 126, '新增', NULL, 'prize:fan:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (129, 126, '修改', NULL, 'prize:fan:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (130, 126, '删除', NULL, 'prize:fan:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (131, 120, '抽奖订单', 'prize/draw', 'prize:draw:list', 1, 'icon-order', 3);
INSERT INTO `sys_menu` VALUES (132, 131, '查看', NULL, 'prize:draw:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (140, 0, '福利管理', NULL, NULL, 0, 'icon-renwu', 30);
INSERT INTO `sys_menu` VALUES (141, 140, '赏屋管理', 'welfare/house', 'welfare:house:list', 1, 'icon-shouye', 1);
INSERT INTO `sys_menu` VALUES (142, 141, '查看', NULL, 'welfare:house:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (143, 141, '新增', NULL, 'welfare:house:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (144, 141, '详情', NULL, 'welfare:house:info', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (145, 141, '修改', NULL, 'welfare:house:update', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (146, 141, '开奖', NULL, 'welfare:house:draw', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (147, 141, '删除', NULL, 'welfare:house:delete', 2, NULL, 6);
INSERT INTO `sys_menu` VALUES (148, 140, '任务配置', 'welfare/task', 'welfare:task:list', 1, 'icon-renwu1', 2);
INSERT INTO `sys_menu` VALUES (149, 148, '查看', NULL, 'welfare:task:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (150, 148, '新增', NULL, 'welfare:task:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (151, 148, '修改', NULL, 'welfare:task:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (152, 148, '删除', NULL, 'welfare:task:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (153, 140, '转盘配置', 'welfare/turntable', 'welfare:turntable:list', 1, 'icon-zonghe', 3);
INSERT INTO `sys_menu` VALUES (154, 153, '查看', NULL, 'welfare:turntable:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (155, 153, '新增', NULL, 'welfare:turntable:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (156, 153, '修改', NULL, 'welfare:turntable:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (157, 153, '删除', NULL, 'welfare:turntable:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (158, 140, 'CDK管理', 'welfare/cdk', 'welfare:cdk:list', 1, 'icon-peizhilb', 4);
INSERT INTO `sys_menu` VALUES (159, 158, '查看', NULL, 'welfare:cdk:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (160, 158, '新增', NULL, 'welfare:cdk:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (161, 158, '修改', NULL, 'welfare:cdk:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (162, 158, '删除', NULL, 'welfare:cdk:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (163, 162, '查看', NULL, 'messageZx:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (164, 162, '注销', NULL, 'messageZx:shenhe', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (165, 77, '添加', NULL, 'shopManage:add', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (166, 77, '修改', NULL, 'shopManage:update', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (167, 77, '封禁', NULL, 'shopManage:fengjin', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (169, 168, '查看', NULL, 'mission:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (171, 0, '优惠券管理', 'coupon/template', 'coupon:template:list', 1, 'icon-jifen', 40);
INSERT INTO `sys_menu` VALUES (172, 171, '查看', NULL, 'coupon:template:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (173, 171, '新增', NULL, 'coupon:template:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (174, 171, '详情', NULL, 'coupon:template:info', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (175, 171, '修改', NULL, 'coupon:template:update', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (176, 171, '删除', NULL, 'coupon:template:delete', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (177, 174, '修改', NULL, 'vipPrivilege:update', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (178, 174, '删除', NULL, 'vipPrivilege:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (181, 0, '赏袋查询', 'cabinet/bag', 'cabinet:bag:page', 1, 'icon-shoucang', 48);
INSERT INTO `sys_menu` VALUES (182, 181, '查看', NULL, 'cabinet:bag:page', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (184, 250, '签到配置', 'collectionList', NULL, 1, 'svg:cat-code.svg', 1);
INSERT INTO `sys_menu` VALUES (185, 184, '查看', NULL, 'collectionList:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (186, 184, '添加', NULL, 'collectionList:add', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (187, 184, '修改', NULL, 'collectionList:update', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (188, 184, '删除', NULL, 'collectionList:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (189, 250, '任务配置', 'questionType', NULL, 1, 'svg:collection-fill.svg', 2);
INSERT INTO `sys_menu` VALUES (190, 0, '内容管理', NULL, NULL, 0, 'icon-xinxi', 60);
INSERT INTO `sys_menu` VALUES (191, 190, '帮助中心文章', 'help/article', 'help:article:list', 1, 'icon-xinxi', 1);
INSERT INTO `sys_menu` VALUES (192, 191, '查看', NULL, 'help:article:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (193, 191, '分类查看', NULL, 'help:category:list', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (194, 191, '分类新增', NULL, 'help:category:save', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (195, 191, '分类修改', NULL, 'help:category:update', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (196, 191, '分类删除', NULL, 'help:category:delete', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (197, 191, '文章新增', NULL, 'help:article:save', 2, NULL, 6);
INSERT INTO `sys_menu` VALUES (198, 191, '文章详情', NULL, 'help:article:info', 2, NULL, 7);
INSERT INTO `sys_menu` VALUES (199, 191, '文章修改', NULL, 'help:article:update', 2, NULL, 8);
INSERT INTO `sys_menu` VALUES (200, 191, '文章删除', NULL, 'help:article:delete', 2, NULL, 9);
INSERT INTO `sys_menu` VALUES (201, 190, '意见反馈', 'feedback', 'feedback:list', 1, 'icon-pinglun', 2);
INSERT INTO `sys_menu` VALUES (202, 201, '查看', NULL, 'feedback:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (203, 201, '详情', NULL, 'feedback:info', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (204, 201, '处理', NULL, 'feedback:status', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (205, 201, '删除', NULL, 'feedback:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (206, 0, '账号注销', 'cancelAccount', 'cancelAccount:list', 1, 'icon-yonghu', 61);
INSERT INTO `sys_menu` VALUES (207, 206, '查看', NULL, 'cancelAccount:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (208, 206, '详情', NULL, 'cancelAccount:info', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (209, 206, '审核', NULL, 'cancelAccount:process', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (210, 0, '财务中心', NULL, NULL, 0, 'icon-order', 45);
INSERT INTO `sys_menu` VALUES (216, 210, '提现记录', 'withdrawRecord', NULL, 1, 'icon-order', 1);
INSERT INTO `sys_menu` VALUES (217, 210, '提现账户', 'withdrawalAccount', NULL, 1, 'icon-geren', 2);
INSERT INTO `sys_menu` VALUES (218, 0, '消息中心', NULL, NULL, 0, 'icon-xiaoxi', 55);
INSERT INTO `sys_menu` VALUES (219, 218, '消息管理', 'message', NULL, 1, 'icon-xiaoxi', 1);
INSERT INTO `sys_menu` VALUES (220, 0, '配置管理', NULL, NULL, 0, 'icon-peizhi', 65);
INSERT INTO `sys_menu` VALUES (221, 220, '短信模板', 'smsTemplate', NULL, 1, 'icon-xinxi', 1);
INSERT INTO `sys_menu` VALUES (222, 100, '商城售后', 'mall/refund', 'mall:refund:list', 1, 'icon-order', 4);
INSERT INTO `sys_menu` VALUES (223, 222, '查看', NULL, 'mall:refund:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (224, 222, '详情', NULL, 'mall:refund:info', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (225, 222, '审核', NULL, 'mall:refund:audit', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (228, 190, '用户协议', '/settings/protocol/user', NULL, 1, 'icon-xinxi', 3);
INSERT INTO `sys_menu` VALUES (229, 190, '隐私政策', '/settings/protocol/privacy', NULL, 1, 'icon-xinxi', 4);
INSERT INTO `sys_menu` VALUES (230, 190, '发货须知', '/settings/protocol/delivery', NULL, 1, 'icon-xinxi', 5);
INSERT INTO `sys_menu` VALUES (231, 190, 'PLUS赏说明', '/settings/protocol/plus-draw', NULL, 1, 'icon-xinxi', 6);
INSERT INTO `sys_menu` VALUES (232, 190, '一番赏说明', '/settings/protocol/fan-draw', NULL, 1, 'icon-xinxi', 7);
INSERT INTO `sys_menu` VALUES (233, 190, '关于我们', '/settings/about', NULL, 1, 'icon-xinxi', 8);
INSERT INTO `sys_menu` VALUES (234, 100, '商城运费', '/business/mall-freight', 'couponYhq:update', 2, NULL, 5);
INSERT INTO `sys_menu` VALUES (235, 238, '邀请配置', '/settings/invite', NULL, 1, 'icon-jifen', 1);
INSERT INTO `sys_menu` VALUES (236, 238, '客服配置', '/settings/customer-service', NULL, 1, 'icon-xinxi', 2);
INSERT INTO `sys_menu` VALUES (237, 1, '文件存储', '/system/file-storage', 'sys:config:list', 2, NULL, 8);
INSERT INTO `sys_menu` VALUES (238, 0, '运营配置', NULL, NULL, 0, 'icon-peizhi', 45);
INSERT INTO `sys_menu` VALUES (239, 238, '在线客服', '/business/customer-chat', NULL, 1, 'icon-xinxi', 3);
INSERT INTO `sys_menu` VALUES (240, 33, '查看', NULL, 'home:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (241, 239, '查看', NULL, 'destination:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (242, 239, '添加', NULL, 'destination:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (243, 239, '修改', NULL, 'destination:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (244, 239, '删除', NULL, 'destination:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (245, 1, '物流查询', '/system/logistics', 'sys:config:list', 1, 'icon-peizhi', 9);
INSERT INTO `sys_menu` VALUES (246, 100, '商品品牌', 'mall/brand', 'mall:brand:list', 1, 'icon-shangpin', 2);
INSERT INTO `sys_menu` VALUES (247, 246, '查看', NULL, 'mall:brand:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (248, 246, '新增', NULL, 'mall:brand:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (249, 246, '修改', NULL, 'mall:brand:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (250, 246, '删除', NULL, 'mall:brand:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (251, 100, '商品尺寸', 'mall/dimension', 'mall:dimension:list', 1, 'icon-shangpin', 3);
INSERT INTO `sys_menu` VALUES (252, 251, '查看', NULL, 'mall:dimension:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (253, 251, '新增', NULL, 'mall:dimension:save', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (254, 251, '修改', NULL, 'mall:dimension:update', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (255, 251, '删除', NULL, 'mall:dimension:delete', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (256, 106, '物流查询', NULL, 'mall:order:logistics', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (257, 253, '删除', NULL, 'citys:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (258, 225, '国家管理', 'country', NULL, 1, 'svg:all.svg', 6);
INSERT INTO `sys_menu` VALUES (259, 258, '查看', NULL, 'country:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (260, 258, '添加', NULL, 'country:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (261, 258, '修改', NULL, 'country:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (262, 258, '删除', NULL, 'country:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (263, 154, '查看', NULL, 'travelProducts:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (264, 154, '添加', NULL, 'travelProducts:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (265, 154, '删除', NULL, 'travelProducts:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (266, 204, '商品规格', 'specification', NULL, 1, 'svg:all.svg', 3);
INSERT INTO `sys_menu` VALUES (267, 266, '查看', NULL, 'specification:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (268, 266, '添加', NULL, 'specification:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (269, 266, '修改', NULL, 'specification:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (270, 266, '删除', NULL, 'specification:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (271, 204, '商城首页装修', 'shopConfig', NULL, 1, 'svg:chart-relation.svg', 4);
INSERT INTO `sys_menu` VALUES (272, 271, '查看', NULL, 'shopConfig:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (273, 271, '添加', NULL, 'shopConfig:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (274, 271, '修改', NULL, 'shopConfig:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (275, 271, '删除', NULL, 'shopConfig:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (276, 204, '自营订单', 'orderAdmin', NULL, 1, 'svg:picside-fill.svg', 5);
INSERT INTO `sys_menu` VALUES (277, 276, '查看', NULL, 'orderAdmin:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (278, 276, '退款', NULL, 'orderAdmin:refund', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (279, 276, '发货', NULL, 'orderAdmin:deliver', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (280, 204, '待处理订单', 'disposeOrder', NULL, 1, 'svg:database-plus.svg', 6);
INSERT INTO `sys_menu` VALUES (281, 280, '查看', NULL, 'disposeOrder:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (282, 250, '违约配置', 'defaultType', NULL, 1, 'svg:chart-relation.svg', 4);
INSERT INTO `sys_menu` VALUES (283, 282, '查看', NULL, 'defaultType:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (284, 282, '添加', NULL, 'defaultType:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (285, 282, '修改', NULL, 'defaultType:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (286, 282, '删除', NULL, 'defaultType:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (287, 0, '日志管理', 'sysLog', NULL, 1, 'svg:chart-relation.svg1', 7);
INSERT INTO `sys_menu` VALUES (288, 287, '查看', NULL, 'sys:log:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (289, 0, '账号注销', 'cancelAccount', 'cancelAccount:list', 1, 'icon-yonghu', 61);
INSERT INTO `sys_menu` VALUES (290, 289, '查看', NULL, 'cancelAccount:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (291, 289, '详情', NULL, 'cancelAccount:info', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (292, 289, '审核', NULL, 'cancelAccount:process', 2, NULL, 3);

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'URL地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '文件上传' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_oss
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(0) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'super', 10, '2021-06-04 17:38:28');
INSERT INTO `sys_role` VALUES (2, '运营只读', '仅商城订单查看，无发货/商品写权限', 1, '2026-07-18 05:44:10');
INSERT INTO `sys_role` VALUES (4, '普通用户', '普通用户', 2, '2021-09-10 15:33:47');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(0) NULL DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(0) NULL DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15017 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色与菜单对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (13096, 4, 105);
INSERT INTO `sys_role_menu` VALUES (13097, 4, 161);
INSERT INTO `sys_role_menu` VALUES (13105, 4, 173);
INSERT INTO `sys_role_menu` VALUES (13117, 4, 162);
INSERT INTO `sys_role_menu` VALUES (13118, 4, 163);
INSERT INTO `sys_role_menu` VALUES (13119, 4, 164);
INSERT INTO `sys_role_menu` VALUES (13120, 4, 154);
INSERT INTO `sys_role_menu` VALUES (13121, 4, 263);
INSERT INTO `sys_role_menu` VALUES (13122, 4, 264);
INSERT INTO `sys_role_menu` VALUES (13123, 4, 265);
INSERT INTO `sys_role_menu` VALUES (13124, 4, 155);
INSERT INTO `sys_role_menu` VALUES (13125, 4, 204);
INSERT INTO `sys_role_menu` VALUES (13137, 4, 205);
INSERT INTO `sys_role_menu` VALUES (13139, 4, 207);
INSERT INTO `sys_role_menu` VALUES (13141, 4, 209);
INSERT INTO `sys_role_menu` VALUES (13142, 4, 266);
INSERT INTO `sys_role_menu` VALUES (13143, 4, 267);
INSERT INTO `sys_role_menu` VALUES (13144, 4, 268);
INSERT INTO `sys_role_menu` VALUES (13145, 4, 269);
INSERT INTO `sys_role_menu` VALUES (13146, 4, 270);
INSERT INTO `sys_role_menu` VALUES (13147, 4, 271);
INSERT INTO `sys_role_menu` VALUES (13148, 4, 272);
INSERT INTO `sys_role_menu` VALUES (13149, 4, 273);
INSERT INTO `sys_role_menu` VALUES (13150, 4, 274);
INSERT INTO `sys_role_menu` VALUES (13151, 4, 275);
INSERT INTO `sys_role_menu` VALUES (13152, 4, 276);
INSERT INTO `sys_role_menu` VALUES (13153, 4, 277);
INSERT INTO `sys_role_menu` VALUES (13154, 4, 278);
INSERT INTO `sys_role_menu` VALUES (13155, 4, 279);
INSERT INTO `sys_role_menu` VALUES (13156, 4, 280);
INSERT INTO `sys_role_menu` VALUES (13157, 4, 281);
INSERT INTO `sys_role_menu` VALUES (13159, 4, 169);
INSERT INTO `sys_role_menu` VALUES (13165, 4, 244);
INSERT INTO `sys_role_menu` VALUES (13172, 4, 216);
INSERT INTO `sys_role_menu` VALUES (13173, 4, 217);
INSERT INTO `sys_role_menu` VALUES (13175, 4, 219);
INSERT INTO `sys_role_menu` VALUES (13176, 4, 250);
INSERT INTO `sys_role_menu` VALUES (13177, 4, 184);
INSERT INTO `sys_role_menu` VALUES (13178, 4, 185);
INSERT INTO `sys_role_menu` VALUES (13179, 4, 186);
INSERT INTO `sys_role_menu` VALUES (13180, 4, 187);
INSERT INTO `sys_role_menu` VALUES (13181, 4, 188);
INSERT INTO `sys_role_menu` VALUES (13182, 4, 189);
INSERT INTO `sys_role_menu` VALUES (13183, 4, 190);
INSERT INTO `sys_role_menu` VALUES (13184, 4, 191);
INSERT INTO `sys_role_menu` VALUES (13185, 4, 192);
INSERT INTO `sys_role_menu` VALUES (13186, 4, 193);
INSERT INTO `sys_role_menu` VALUES (13187, 4, 245);
INSERT INTO `sys_role_menu` VALUES (13188, 4, 246);
INSERT INTO `sys_role_menu` VALUES (13189, 4, 247);
INSERT INTO `sys_role_menu` VALUES (13190, 4, 248);
INSERT INTO `sys_role_menu` VALUES (13191, 4, 249);
INSERT INTO `sys_role_menu` VALUES (13196, 4, 149);
INSERT INTO `sys_role_menu` VALUES (13197, 4, 165);
INSERT INTO `sys_role_menu` VALUES (13198, 4, 166);
INSERT INTO `sys_role_menu` VALUES (13199, 4, 167);
INSERT INTO `sys_role_menu` VALUES (13200, 4, 225);
INSERT INTO `sys_role_menu` VALUES (13201, 4, 171);
INSERT INTO `sys_role_menu` VALUES (13202, 4, 172);
INSERT INTO `sys_role_menu` VALUES (13205, 4, 228);
INSERT INTO `sys_role_menu` VALUES (13206, 4, 229);
INSERT INTO `sys_role_menu` VALUES (13207, 4, 230);
INSERT INTO `sys_role_menu` VALUES (13208, 4, 251);
INSERT INTO `sys_role_menu` VALUES (13209, 4, 252);
INSERT INTO `sys_role_menu` VALUES (13210, 4, 253);
INSERT INTO `sys_role_menu` VALUES (13211, 4, 256);
INSERT INTO `sys_role_menu` VALUES (13212, 4, 257);
INSERT INTO `sys_role_menu` VALUES (13213, 4, 254);
INSERT INTO `sys_role_menu` VALUES (13214, 4, 255);
INSERT INTO `sys_role_menu` VALUES (13215, 4, 258);
INSERT INTO `sys_role_menu` VALUES (13216, 4, 259);
INSERT INTO `sys_role_menu` VALUES (13217, 4, 260);
INSERT INTO `sys_role_menu` VALUES (13218, 4, 261);
INSERT INTO `sys_role_menu` VALUES (13219, 4, 262);
INSERT INTO `sys_role_menu` VALUES (13220, 4, 144);
INSERT INTO `sys_role_menu` VALUES (13221, 4, 145);
INSERT INTO `sys_role_menu` VALUES (13222, 4, 146);
INSERT INTO `sys_role_menu` VALUES (13223, 4, 147);
INSERT INTO `sys_role_menu` VALUES (13224, 4, 148);
INSERT INTO `sys_role_menu` VALUES (13225, 4, 128);
INSERT INTO `sys_role_menu` VALUES (13226, 4, 116);
INSERT INTO `sys_role_menu` VALUES (13227, 4, 117);
INSERT INTO `sys_role_menu` VALUES (13228, 4, 118);
INSERT INTO `sys_role_menu` VALUES (13229, 4, 119);
INSERT INTO `sys_role_menu` VALUES (13230, 4, 120);
INSERT INTO `sys_role_menu` VALUES (13231, 4, 174);
INSERT INTO `sys_role_menu` VALUES (13232, 4, 175);
INSERT INTO `sys_role_menu` VALUES (13233, 4, 176);
INSERT INTO `sys_role_menu` VALUES (13234, 4, 177);
INSERT INTO `sys_role_menu` VALUES (13235, 4, 178);
INSERT INTO `sys_role_menu` VALUES (13236, 4, 231);
INSERT INTO `sys_role_menu` VALUES (13237, 4, 232);
INSERT INTO `sys_role_menu` VALUES (13238, 4, 233);
INSERT INTO `sys_role_menu` VALUES (13244, 4, 150);
INSERT INTO `sys_role_menu` VALUES (13245, 4, 151);
INSERT INTO `sys_role_menu` VALUES (13246, 4, 152);
INSERT INTO `sys_role_menu` VALUES (13247, 4, 159);
INSERT INTO `sys_role_menu` VALUES (13248, 4, 160);
INSERT INTO `sys_role_menu` VALUES (13252, 4, 126);
INSERT INTO `sys_role_menu` VALUES (13253, 4, 2);
INSERT INTO `sys_role_menu` VALUES (13254, 4, 15);
INSERT INTO `sys_role_menu` VALUES (13255, 4, 16);
INSERT INTO `sys_role_menu` VALUES (13256, 4, 17);
INSERT INTO `sys_role_menu` VALUES (13257, 4, 18);
INSERT INTO `sys_role_menu` VALUES (13258, 4, 3);
INSERT INTO `sys_role_menu` VALUES (13259, 4, 19);
INSERT INTO `sys_role_menu` VALUES (13260, 4, 20);
INSERT INTO `sys_role_menu` VALUES (13261, 4, 21);
INSERT INTO `sys_role_menu` VALUES (13262, 4, 22);
INSERT INTO `sys_role_menu` VALUES (13263, 4, 4);
INSERT INTO `sys_role_menu` VALUES (13264, 4, 23);
INSERT INTO `sys_role_menu` VALUES (13265, 4, 24);
INSERT INTO `sys_role_menu` VALUES (13266, 4, 25);
INSERT INTO `sys_role_menu` VALUES (13267, 4, 26);
INSERT INTO `sys_role_menu` VALUES (13268, 4, NULL);
INSERT INTO `sys_role_menu` VALUES (14194, 1, 263);
INSERT INTO `sys_role_menu` VALUES (14195, 1, 264);
INSERT INTO `sys_role_menu` VALUES (14196, 1, 265);
INSERT INTO `sys_role_menu` VALUES (14208, 1, 266);
INSERT INTO `sys_role_menu` VALUES (14209, 1, 267);
INSERT INTO `sys_role_menu` VALUES (14210, 1, 268);
INSERT INTO `sys_role_menu` VALUES (14211, 1, 269);
INSERT INTO `sys_role_menu` VALUES (14212, 1, 270);
INSERT INTO `sys_role_menu` VALUES (14213, 1, 271);
INSERT INTO `sys_role_menu` VALUES (14214, 1, 272);
INSERT INTO `sys_role_menu` VALUES (14215, 1, 273);
INSERT INTO `sys_role_menu` VALUES (14216, 1, 274);
INSERT INTO `sys_role_menu` VALUES (14217, 1, 275);
INSERT INTO `sys_role_menu` VALUES (14218, 1, 276);
INSERT INTO `sys_role_menu` VALUES (14219, 1, 277);
INSERT INTO `sys_role_menu` VALUES (14220, 1, 278);
INSERT INTO `sys_role_menu` VALUES (14221, 1, 279);
INSERT INTO `sys_role_menu` VALUES (14222, 1, 280);
INSERT INTO `sys_role_menu` VALUES (14223, 1, 281);
INSERT INTO `sys_role_menu` VALUES (14231, 1, 244);
INSERT INTO `sys_role_menu` VALUES (14257, 1, 282);
INSERT INTO `sys_role_menu` VALUES (14258, 1, 283);
INSERT INTO `sys_role_menu` VALUES (14259, 1, 284);
INSERT INTO `sys_role_menu` VALUES (14260, 1, 285);
INSERT INTO `sys_role_menu` VALUES (14261, 1, 286);
INSERT INTO `sys_role_menu` VALUES (14281, 1, 257);
INSERT INTO `sys_role_menu` VALUES (14282, 1, 258);
INSERT INTO `sys_role_menu` VALUES (14283, 1, 259);
INSERT INTO `sys_role_menu` VALUES (14284, 1, 260);
INSERT INTO `sys_role_menu` VALUES (14285, 1, 261);
INSERT INTO `sys_role_menu` VALUES (14286, 1, 262);
INSERT INTO `sys_role_menu` VALUES (14311, 1, 287);
INSERT INTO `sys_role_menu` VALUES (14312, 1, 288);
INSERT INTO `sys_role_menu` VALUES (14337, 1, -666666);
INSERT INTO `sys_role_menu` VALUES (14594, 1, 1);
INSERT INTO `sys_role_menu` VALUES (14595, 1, 2);
INSERT INTO `sys_role_menu` VALUES (14596, 1, 3);
INSERT INTO `sys_role_menu` VALUES (14597, 1, 4);
INSERT INTO `sys_role_menu` VALUES (14598, 1, 5);
INSERT INTO `sys_role_menu` VALUES (14599, 1, 6);
INSERT INTO `sys_role_menu` VALUES (14600, 1, 7);
INSERT INTO `sys_role_menu` VALUES (14601, 1, 8);
INSERT INTO `sys_role_menu` VALUES (14602, 1, 9);
INSERT INTO `sys_role_menu` VALUES (14603, 1, 10);
INSERT INTO `sys_role_menu` VALUES (14604, 1, 11);
INSERT INTO `sys_role_menu` VALUES (14605, 1, 12);
INSERT INTO `sys_role_menu` VALUES (14606, 1, 13);
INSERT INTO `sys_role_menu` VALUES (14607, 1, 14);
INSERT INTO `sys_role_menu` VALUES (14608, 1, 15);
INSERT INTO `sys_role_menu` VALUES (14609, 1, 16);
INSERT INTO `sys_role_menu` VALUES (14610, 1, 17);
INSERT INTO `sys_role_menu` VALUES (14611, 1, 18);
INSERT INTO `sys_role_menu` VALUES (14612, 1, 19);
INSERT INTO `sys_role_menu` VALUES (14613, 1, 20);
INSERT INTO `sys_role_menu` VALUES (14614, 1, 21);
INSERT INTO `sys_role_menu` VALUES (14615, 1, 22);
INSERT INTO `sys_role_menu` VALUES (14616, 1, 23);
INSERT INTO `sys_role_menu` VALUES (14617, 1, 24);
INSERT INTO `sys_role_menu` VALUES (14618, 1, 25);
INSERT INTO `sys_role_menu` VALUES (14619, 1, 26);
INSERT INTO `sys_role_menu` VALUES (14620, 1, 27);
INSERT INTO `sys_role_menu` VALUES (14621, 1, 28);
INSERT INTO `sys_role_menu` VALUES (14622, 1, 29);
INSERT INTO `sys_role_menu` VALUES (14623, 1, 30);
INSERT INTO `sys_role_menu` VALUES (14624, 1, 31);
INSERT INTO `sys_role_menu` VALUES (14625, 1, 100);
INSERT INTO `sys_role_menu` VALUES (14626, 1, 101);
INSERT INTO `sys_role_menu` VALUES (14627, 1, 102);
INSERT INTO `sys_role_menu` VALUES (14628, 1, 103);
INSERT INTO `sys_role_menu` VALUES (14629, 1, 104);
INSERT INTO `sys_role_menu` VALUES (14630, 1, 105);
INSERT INTO `sys_role_menu` VALUES (14631, 1, 106);
INSERT INTO `sys_role_menu` VALUES (14632, 1, 107);
INSERT INTO `sys_role_menu` VALUES (14633, 1, 108);
INSERT INTO `sys_role_menu` VALUES (14634, 1, 109);
INSERT INTO `sys_role_menu` VALUES (14636, 1, 111);
INSERT INTO `sys_role_menu` VALUES (14637, 1, 112);
INSERT INTO `sys_role_menu` VALUES (14638, 1, 113);
INSERT INTO `sys_role_menu` VALUES (14639, 1, 116);
INSERT INTO `sys_role_menu` VALUES (14640, 1, 117);
INSERT INTO `sys_role_menu` VALUES (14641, 1, 118);
INSERT INTO `sys_role_menu` VALUES (14642, 1, 119);
INSERT INTO `sys_role_menu` VALUES (14643, 1, 120);
INSERT INTO `sys_role_menu` VALUES (14644, 1, 121);
INSERT INTO `sys_role_menu` VALUES (14645, 1, 122);
INSERT INTO `sys_role_menu` VALUES (14646, 1, 123);
INSERT INTO `sys_role_menu` VALUES (14647, 1, 124);
INSERT INTO `sys_role_menu` VALUES (14648, 1, 125);
INSERT INTO `sys_role_menu` VALUES (14649, 1, 126);
INSERT INTO `sys_role_menu` VALUES (14650, 1, 127);
INSERT INTO `sys_role_menu` VALUES (14651, 1, 128);
INSERT INTO `sys_role_menu` VALUES (14652, 1, 129);
INSERT INTO `sys_role_menu` VALUES (14653, 1, 130);
INSERT INTO `sys_role_menu` VALUES (14654, 1, 131);
INSERT INTO `sys_role_menu` VALUES (14655, 1, 132);
INSERT INTO `sys_role_menu` VALUES (14656, 1, 140);
INSERT INTO `sys_role_menu` VALUES (14657, 1, 141);
INSERT INTO `sys_role_menu` VALUES (14658, 1, 142);
INSERT INTO `sys_role_menu` VALUES (14659, 1, 143);
INSERT INTO `sys_role_menu` VALUES (14660, 1, 144);
INSERT INTO `sys_role_menu` VALUES (14661, 1, 145);
INSERT INTO `sys_role_menu` VALUES (14662, 1, 146);
INSERT INTO `sys_role_menu` VALUES (14663, 1, 147);
INSERT INTO `sys_role_menu` VALUES (14664, 1, 148);
INSERT INTO `sys_role_menu` VALUES (14665, 1, 149);
INSERT INTO `sys_role_menu` VALUES (14666, 1, 150);
INSERT INTO `sys_role_menu` VALUES (14667, 1, 151);
INSERT INTO `sys_role_menu` VALUES (14668, 1, 152);
INSERT INTO `sys_role_menu` VALUES (14669, 1, 153);
INSERT INTO `sys_role_menu` VALUES (14670, 1, 154);
INSERT INTO `sys_role_menu` VALUES (14671, 1, 155);
INSERT INTO `sys_role_menu` VALUES (14672, 1, 156);
INSERT INTO `sys_role_menu` VALUES (14673, 1, 157);
INSERT INTO `sys_role_menu` VALUES (14674, 1, 158);
INSERT INTO `sys_role_menu` VALUES (14675, 1, 159);
INSERT INTO `sys_role_menu` VALUES (14676, 1, 160);
INSERT INTO `sys_role_menu` VALUES (14677, 1, 161);
INSERT INTO `sys_role_menu` VALUES (14678, 1, 162);
INSERT INTO `sys_role_menu` VALUES (14679, 1, 163);
INSERT INTO `sys_role_menu` VALUES (14680, 1, 164);
INSERT INTO `sys_role_menu` VALUES (14681, 1, 165);
INSERT INTO `sys_role_menu` VALUES (14682, 1, 166);
INSERT INTO `sys_role_menu` VALUES (14683, 1, 167);
INSERT INTO `sys_role_menu` VALUES (14685, 1, 169);
INSERT INTO `sys_role_menu` VALUES (14687, 1, 171);
INSERT INTO `sys_role_menu` VALUES (14688, 1, 172);
INSERT INTO `sys_role_menu` VALUES (14689, 1, 173);
INSERT INTO `sys_role_menu` VALUES (14690, 1, 174);
INSERT INTO `sys_role_menu` VALUES (14691, 1, 175);
INSERT INTO `sys_role_menu` VALUES (14692, 1, 176);
INSERT INTO `sys_role_menu` VALUES (14693, 1, 177);
INSERT INTO `sys_role_menu` VALUES (14694, 1, 178);
INSERT INTO `sys_role_menu` VALUES (14696, 1, 181);
INSERT INTO `sys_role_menu` VALUES (14697, 1, 182);
INSERT INTO `sys_role_menu` VALUES (14698, 1, 184);
INSERT INTO `sys_role_menu` VALUES (14699, 1, 185);
INSERT INTO `sys_role_menu` VALUES (14700, 1, 186);
INSERT INTO `sys_role_menu` VALUES (14701, 1, 187);
INSERT INTO `sys_role_menu` VALUES (14702, 1, 188);
INSERT INTO `sys_role_menu` VALUES (14703, 1, 189);
INSERT INTO `sys_role_menu` VALUES (14704, 1, 190);
INSERT INTO `sys_role_menu` VALUES (14705, 1, 191);
INSERT INTO `sys_role_menu` VALUES (14706, 1, 192);
INSERT INTO `sys_role_menu` VALUES (14707, 1, 193);
INSERT INTO `sys_role_menu` VALUES (14708, 1, 194);
INSERT INTO `sys_role_menu` VALUES (14709, 1, 195);
INSERT INTO `sys_role_menu` VALUES (14710, 1, 196);
INSERT INTO `sys_role_menu` VALUES (14711, 1, 197);
INSERT INTO `sys_role_menu` VALUES (14712, 1, 198);
INSERT INTO `sys_role_menu` VALUES (14713, 1, 199);
INSERT INTO `sys_role_menu` VALUES (14714, 1, 200);
INSERT INTO `sys_role_menu` VALUES (14715, 1, 201);
INSERT INTO `sys_role_menu` VALUES (14716, 1, 202);
INSERT INTO `sys_role_menu` VALUES (14717, 1, 203);
INSERT INTO `sys_role_menu` VALUES (14718, 1, 204);
INSERT INTO `sys_role_menu` VALUES (14719, 1, 205);
INSERT INTO `sys_role_menu` VALUES (14724, 2, 106);
INSERT INTO `sys_role_menu` VALUES (14725, 2, 107);
INSERT INTO `sys_role_menu` VALUES (14726, 2, 108);
INSERT INTO `sys_role_menu` VALUES (14891, 1, 207);
INSERT INTO `sys_role_menu` VALUES (14892, 1, 208);
INSERT INTO `sys_role_menu` VALUES (14893, 1, 209);
INSERT INTO `sys_role_menu` VALUES (14894, 1, 210);
INSERT INTO `sys_role_menu` VALUES (14900, 1, 216);
INSERT INTO `sys_role_menu` VALUES (14901, 1, 217);
INSERT INTO `sys_role_menu` VALUES (14902, 1, 218);
INSERT INTO `sys_role_menu` VALUES (14903, 1, 219);
INSERT INTO `sys_role_menu` VALUES (14904, 1, 220);
INSERT INTO `sys_role_menu` VALUES (14905, 1, 221);
INSERT INTO `sys_role_menu` VALUES (14906, 1, 222);
INSERT INTO `sys_role_menu` VALUES (14907, 1, 223);
INSERT INTO `sys_role_menu` VALUES (14908, 1, 224);
INSERT INTO `sys_role_menu` VALUES (14909, 1, 225);
INSERT INTO `sys_role_menu` VALUES (14925, 1, 228);
INSERT INTO `sys_role_menu` VALUES (14926, 1, 229);
INSERT INTO `sys_role_menu` VALUES (14927, 1, 230);
INSERT INTO `sys_role_menu` VALUES (14928, 1, 231);
INSERT INTO `sys_role_menu` VALUES (14929, 1, 232);
INSERT INTO `sys_role_menu` VALUES (14930, 1, 233);
INSERT INTO `sys_role_menu` VALUES (14976, 1, 245);
INSERT INTO `sys_role_menu` VALUES (14977, 1, 246);
INSERT INTO `sys_role_menu` VALUES (14978, 1, 247);
INSERT INTO `sys_role_menu` VALUES (14979, 1, 248);
INSERT INTO `sys_role_menu` VALUES (14980, 1, 249);
INSERT INTO `sys_role_menu` VALUES (14981, 1, 250);
INSERT INTO `sys_role_menu` VALUES (14982, 1, 251);
INSERT INTO `sys_role_menu` VALUES (14983, 1, 252);
INSERT INTO `sys_role_menu` VALUES (14984, 1, 253);
INSERT INTO `sys_role_menu` VALUES (14985, 1, 254);
INSERT INTO `sys_role_menu` VALUES (14986, 1, 255);
INSERT INTO `sys_role_menu` VALUES (14987, 1, 256);
INSERT INTO `sys_role_menu` VALUES (15005, 1, 235);
INSERT INTO `sys_role_menu` VALUES (15006, 1, 236);
INSERT INTO `sys_role_menu` VALUES (15007, 1, 238);
INSERT INTO `sys_role_menu` VALUES (15008, 1, 239);
INSERT INTO `sys_role_menu` VALUES (15009, 1, 289);
INSERT INTO `sys_role_menu` VALUES (15010, 1, 290);
INSERT INTO `sys_role_menu` VALUES (15011, 1, 291);
INSERT INTO `sys_role_menu` VALUES (15012, 1, 292);
INSERT INTO `sys_role_menu` VALUES (15016, 1, 206);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '盐',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint(0) NULL DEFAULT NULL COMMENT '状态  0：禁用   1：正常',
  `create_user_id` bigint(0) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `inviter_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '8ab9c1970383d0340800009a428450a2cf6db0fc2deef6f8a59c1ec7a7d4848d', 'phase0adminsalt01', NULL, NULL, 1, 1, '2016-11-11 11:11:11', NULL);

-- ----------------------------
-- Table structure for sys_user_address
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_address`;
CREATE TABLE `sys_user_address`  (
  `address_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户地址',
  `lng` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '经度',
  `lat` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '纬度',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '省',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '市',
  `county` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '区/县',
  `address_details` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '详细地址',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `is_default` int(0) NULL DEFAULT NULL COMMENT '默认地址 0：非默认   1：默认',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`address_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 680 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_address
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(0) NULL DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 37 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户与角色对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1);

-- ----------------------------
-- Table structure for sys_user_token
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_token`;
CREATE TABLE `sys_user_token`  (
  `user_id` bigint(0) NOT NULL,
  `token` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'token',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `token`(`token`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统用户Token' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_token
-- ----------------------------

-- ----------------------------
-- Table structure for tb_cabinet_item
-- ----------------------------
DROP TABLE IF EXISTS `tb_cabinet_item`;
CREATE TABLE `tb_cabinet_item`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `goods_type` tinyint(0) NULL DEFAULT 1,
  `source` tinyint(0) NULL DEFAULT NULL COMMENT '1商城 2PLUS 3一番赏',
  `source_order_id` bigint(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0在袋 1已申请发货 2已入魔王柜 3已发货',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_cabinet_item_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1086 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '赏袋' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_cabinet_item
-- ----------------------------

-- ----------------------------
-- Table structure for tb_cancel_account
-- ----------------------------
DROP TABLE IF EXISTS `tb_cancel_account`;
CREATE TABLE `tb_cancel_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0,
  `apply_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `cooling_end_time` datetime(0) NULL DEFAULT NULL COMMENT '鍐烽潤鏈熺粨鏉熸椂闂',
  `process_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_cancel_account_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '账号注销申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_cancel_account
-- ----------------------------

-- ----------------------------
-- Table structure for tb_coupon
-- ----------------------------
DROP TABLE IF EXISTS `tb_coupon`;
CREATE TABLE `tb_coupon`  (
  `coupon_id` int(0) NOT NULL AUTO_INCREMENT,
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券名称',
  `coupon_picture` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `valid_days` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '有效期天数',
  `min_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券可使用订单最低金额',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券抵扣金额',
  `delete_flag` int(0) NULL DEFAULT 0 COMMENT '是否删除 0未删除 -1已删除',
  `is_enable` int(0) NULL DEFAULT NULL COMMENT '是否启用 0未启用 1已启用',
  `coupon_type` int(0) NULL DEFAULT NULL COMMENT '优惠券类型 0全部可用 1活动优惠券',
  `max_receive` int(0) NULL DEFAULT NULL COMMENT '最多领取或购买数量(0为不限制数量)',
  `coupon_num` int(0) NULL DEFAULT NULL COMMENT '优惠券数量',
  PRIMARY KEY (`coupon_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_coupon
-- ----------------------------

-- ----------------------------
-- Table structure for tb_coupon_template
-- ----------------------------
DROP TABLE IF EXISTS `tb_coupon_template`;
CREATE TABLE `tb_coupon_template`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `amount` decimal(10, 2) NOT NULL,
  `threshold` decimal(10, 2) NULL DEFAULT NULL,
  `start_time` datetime(0) NULL DEFAULT NULL,
  `end_time` datetime(0) NULL DEFAULT NULL,
  `total_count` int(0) NULL DEFAULT 0,
  `received_count` int(0) NULL DEFAULT 0,
  `status` tinyint(0) NULL DEFAULT 1,
  `receive_type` tinyint(0) NOT NULL DEFAULT 0 COMMENT '0鍏嶈垂棰嗗彇 1PLUS甯佸厬鎹',
  `coin_cost` int(0) NOT NULL DEFAULT 0 COMMENT 'PLUS甯佸厬鎹㈡墍闇?暟閲',
  `daily_exchange_limit` int(0) NOT NULL DEFAULT 0 COMMENT '姣忎汉姣忔棩鍏戞崲涓婇檺锛?涓嶉檺',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 999014 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '优惠券模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_coupon_template
-- ----------------------------

-- ----------------------------
-- Table structure for tb_coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_coupon_user`;
CREATE TABLE `tb_coupon_user`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券名称',
  `coupon_picture` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券领取时间',
  `employ_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券使用时间',
  `expiration_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券过期时间',
  `min_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券可使用订单最低金额',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券金额',
  `status` int(0) NULL DEFAULT NULL COMMENT '优惠券状态 0正常  1已使用  2已失效',
  `valid_days` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '有效天数',
  `coupon_id` int(0) NULL DEFAULT NULL COMMENT '绑定的优惠券id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 162 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_coupon_user
-- ----------------------------

-- ----------------------------
-- Table structure for tb_customer_chat_message
-- ----------------------------
DROP TABLE IF EXISTS `tb_customer_chat_message`;
CREATE TABLE `tb_customer_chat_message`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL COMMENT 'C端用户 ID（会话归属）',
  `sender_type` tinyint(0) NOT NULL COMMENT '1=用户 2=客服',
  `sender_id` bigint(0) NOT NULL COMMENT '发送者 ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息正文',
  `msg_type` tinyint(0) NOT NULL DEFAULT 1 COMMENT '1=文本 2=商城订单 3=发货订单 4=售后订单',
  `extra_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '订单卡片快照 JSON',
  `read_status` tinyint(0) NULL DEFAULT 0 COMMENT '0=未读 1=已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_customer_chat_user_time`(`user_id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '在线客服聊天记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_customer_chat_message
-- ----------------------------

-- ----------------------------
-- Table structure for tb_delivery_apply
-- ----------------------------
DROP TABLE IF EXISTS `tb_delivery_apply`;
CREATE TABLE `tb_delivery_apply`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `apply_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `item_ids` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `item_count` int(0) NULL DEFAULT 0,
  `freight_amount` decimal(10, 2) NULL DEFAULT NULL,
  `plus_coin_used` decimal(12, 2) NOT NULL COMMENT '杩愯垂鎶垫墸娑堣?PLUS甯',
  `plus_coin_deduct` decimal(10, 2) NOT NULL COMMENT 'PLUS甯佹姷鎵ｈ繍璐归噾棰',
  `coupon_id` bigint(0) NULL DEFAULT NULL COMMENT '浼樻儬鍒窱D',
  `coupon_amount` decimal(10, 2) NOT NULL COMMENT '浼樻儬鍒告姷鎵ｉ噾棰',
  `cash_pay_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '鐜伴噾搴斾粯杩愯垂',
  `freight_paid` tinyint(0) NOT NULL DEFAULT 0 COMMENT '杩愯垂鏄?惁宸叉敮浠樼‘璁?0鍚?1鏄',
  `address_snapshot` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0待处理 1已发货 2已完成',
  `ship_time` datetime(0) NULL DEFAULT NULL,
  `express_company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流公司',
  `express_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_apply_no`(`apply_no`) USING BTREE,
  INDEX `idx_delivery_apply_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 92 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '发货申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_delivery_apply
-- ----------------------------

-- ----------------------------
-- Table structure for tb_demon_cabinet_item
-- ----------------------------
DROP TABLE IF EXISTS `tb_demon_cabinet_item`;
CREATE TABLE `tb_demon_cabinet_item`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `goods_type` tinyint(0) NULL DEFAULT 1,
  `source_draw_result_id` bigint(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0可用 1已消耗',
  `stored_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_demon_cabinet_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 159 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '魔王柜' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_demon_cabinet_item
-- ----------------------------

-- ----------------------------
-- Table structure for tb_draw_order
-- ----------------------------
DROP TABLE IF EXISTS `tb_draw_order`;
CREATE TABLE `tb_draw_order`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_id` bigint(0) NOT NULL,
  `draw_type` tinyint(0) NOT NULL COMMENT '1PLUS 2一番赏',
  `pack_id` bigint(0) NOT NULL,
  `box_id` bigint(0) NULL DEFAULT NULL,
  `draw_count` int(0) NULL DEFAULT 1,
  `original_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '订单原价（现金部分）',
  `plus_coin_used` decimal(12, 2) NOT NULL COMMENT '本单消耗PLUS币数量',
  `plus_coin_deduct` decimal(10, 2) NOT NULL COMMENT 'PLUS币抵扣现金金额',
  `coupon_id` bigint(0) NULL DEFAULT NULL COMMENT '浼樻儬鍒窱D',
  `coupon_amount` decimal(10, 2) NOT NULL COMMENT '浼樻儬鍒告姷鎵ｉ噾棰',
  `pay_amount` decimal(10, 2) NOT NULL,
  `pay_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pay_time` datetime(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已开奖 3已取消',
  `transaction_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_draw_order_no`(`order_no`) USING BTREE,
  INDEX `idx_draw_order_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 253 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '抽奖订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_draw_order
-- ----------------------------

-- ----------------------------
-- Table structure for tb_draw_result
-- ----------------------------
DROP TABLE IF EXISTS `tb_draw_result`;
CREATE TABLE `tb_draw_result`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `draw_order_id` bigint(0) NOT NULL,
  `user_id` bigint(0) NOT NULL,
  `prize_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `prize_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `goods_type` tinyint(0) NULL DEFAULT 1,
  `is_duplicate` tinyint(0) NULL DEFAULT 0,
  `user_choice` tinyint(0) NULL DEFAULT 0 COMMENT '0未选择 1购买 2不购买',
  `cabinet_item_id` bigint(0) NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_draw_result_order_id`(`draw_order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 622 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '抽奖结果' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_draw_result
-- ----------------------------

-- ----------------------------
-- Table structure for tb_feedback
-- ----------------------------
DROP TABLE IF EXISTS `tb_feedback`;
CREATE TABLE `tb_feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NULL DEFAULT NULL,
  `contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `device_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `status` tinyint(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_feedback_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '意见反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for tb_help_article
-- ----------------------------
DROP TABLE IF EXISTS `tb_help_article`;
CREATE TABLE `tb_help_article`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `category_id` bigint(0) NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `sort` int(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_help_article_category_id`(`category_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 113 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帮助文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_help_article
-- ----------------------------
INSERT INTO `tb_help_article` VALUES (10, 7, '如何下单', '<p>选择商品 → 确认订单 → 支付 → 等待发货或放入赏袋。</p>', 1, '2026-07-17 15:54:12', '2026-07-17 15:54:12');

-- ----------------------------
-- Table structure for tb_help_category
-- ----------------------------
DROP TABLE IF EXISTS `tb_help_category`;
CREATE TABLE `tb_help_category`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `sort` int(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 82 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帮助分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_help_category
-- ----------------------------
INSERT INTO `tb_help_category` VALUES (7, '购物指南', 1, '2026-07-17 15:54:12');

-- ----------------------------
-- Table structure for tb_mall_brand
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_brand`;
CREATE TABLE `tb_mall_brand`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '品牌名称',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '品牌 Logo',
  `sort` int(0) NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_mall_brand_name`(`name`) USING BTREE,
  INDEX `idx_mall_brand_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城商品品牌' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_brand
-- ----------------------------
INSERT INTO `tb_mall_brand` VALUES (1, 'Good Smile Company', NULL, 10, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (2, 'Max Factory', NULL, 20, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (3, '万代 Bandai', NULL, 30, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (4, 'MegaHouse', NULL, 40, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (5, 'Alter', NULL, 50, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (6, 'FREEing', NULL, 60, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (7, '寿屋 Kotobukiya', NULL, 70, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (8, 'UP Art STUDIO', NULL, 80, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (9, '泡泡玛特 POP MART', NULL, 90, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (11, 'FuRyu', NULL, 110, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (12, 'SEGA', NULL, 120, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_brand` VALUES (13, '三丽鸥 Sanrio', NULL, 130, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');

-- ----------------------------
-- Table structure for tb_mall_category
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_category`;
CREATE TABLE `tb_mall_category`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类编码，对应商品 category 字段',
  `sort` int(0) NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '0隐藏 1展示',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_mall_category_code`(`code`) USING BTREE,
  UNIQUE INDEX `uk_mall_category_name`(`name`) USING BTREE,
  INDEX `idx_mall_category_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城商品分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_category
-- ----------------------------
INSERT INTO `tb_mall_category` VALUES (1, '手办雕像', 'figure', 10, 1, '2026-08-18 15:31:44', '2026-08-18 16:09:38');
INSERT INTO `tb_mall_category` VALUES (2, '机甲拼装', 'mecha', 20, 1, '2026-08-18 15:31:44', '2026-08-18 15:31:44');
INSERT INTO `tb_mall_category` VALUES (3, '潮流萌物', 'cute', 30, 1, '2026-08-18 15:31:44', '2026-08-18 15:31:44');
INSERT INTO `tb_mall_category` VALUES (4, '一番赏单品', 'prize', 40, 1, '2026-08-18 15:31:44', '2026-08-18 15:31:44');
INSERT INTO `tb_mall_category` VALUES (5, '周边', 'peripheral', 50, 1, '2026-08-18 15:31:44', '2026-08-18 15:31:44');

-- ----------------------------
-- Table structure for tb_mall_dimension
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_dimension`;
CREATE TABLE `tb_mall_dimension`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '尺寸描述',
  `sort` int(0) NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_mall_dimension_name`(`name`) USING BTREE,
  INDEX `idx_mall_dimension_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城商品尺寸' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_dimension
-- ----------------------------
INSERT INTO `tb_mall_dimension` VALUES (2, '1/8 比例（H约220mm）', 20, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (3, 'Q版景品（H约100mm）', 30, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (4, 'RG 拼装（H约130mm）', 40, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (5, '拼装模型（H约180mm）', 50, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (6, '盲盒单盒（H约70mm）', 60, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (7, '毛绒公仔（H约200mm）', 70, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (8, '亚克力立牌（H约150mm）', 80, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (9, '徽章套装（直径约58mm）', 90, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (10, '钥匙扣挂件（H约80mm）', 100, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (11, '雕像（H约300mm）', 110, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_dimension` VALUES (12, '景品手办（H约120mm）', 120, 1, '2026-08-10 14:54:11', '2026-08-10 14:54:11');

-- ----------------------------
-- Table structure for tb_mall_goods
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_goods`;
CREATE TABLE `tb_mall_goods`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `price` decimal(10, 2) NOT NULL,
  `origin_price` decimal(10, 2) NULL DEFAULT NULL,
  `stock` int(0) NULL DEFAULT 0,
  `sales` int(0) NULL DEFAULT 0,
  `goods_type` tinyint(0) NULL DEFAULT 1 COMMENT '1现货 2预售',
  `tag` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `brand` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '品牌',
  `dimensions` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '尺寸',
  `release_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '发售价格',
  `detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `detail_images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详情展示图 JSON 数组',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '0下架 1上架',
  `sort` int(0) NULL DEFAULT 0,
  `freight_base` decimal(10, 2) NULL DEFAULT NULL COMMENT '单独基础运费（元），NULL 跟随 mall_freight_base',
  `freight_free_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '单独包邮门槛（元），NULL 跟随 mall_freight_free_amount',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_mall_goods_category`(`category`) USING BTREE,
  INDEX `idx_mall_goods_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 151 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城商品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_goods
-- ----------------------------
INSERT INTO `tb_mall_goods` VALUES (10, '初音未来 雪未来 1/7 手办', 'figure', 'https://tu.mianyazuju.com/2026/08/10/4889aad1-385f-460e-8c29-7164970cf77b.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/4889aad1-385f-460e-8c29-7164970cf77b.jpg\",\"https://tu.mianyazuju.com/2026/08/10/15a47cab-59b6-4a83-86d3-c5678eb2c798.jpg\",\"https://tu.mianyazuju.com/2026/08/10/6284197e-1136-4df2-996b-ef45920d7332.jpg\"]', 299.00, 399.00, 79, 257, 1, '热卖', 'Good Smile Company', '1/7 比例（H约240mm）', NULL, '<p>正版授权 PVC 完成品，雪未来主题配色，附展示底座。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/4889aad1-385f-460e-8c29-7164970cf77b.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/15a47cab-59b6-4a83-86d3-c5678eb2c798.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/6284197e-1136-4df2-996b-ef45920d7332.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 100, NULL, NULL, '2026-07-17 15:52:57', '2026-08-25 10:15:32');
INSERT INTO `tb_mall_goods` VALUES (11, '鬼灭之刃 炭治郎 Q版景品', 'figure', 'https://tu.mianyazuju.com/2026/08/10/62558325-2ef1-470d-ba97-dfecbdb1a68c.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/62558325-2ef1-470d-ba97-dfecbdb1a68c.jpg\",\"https://tu.mianyazuju.com/2026/08/10/e9de8bae-c48b-4900-aca6-4649917f70bd.jpg\",\"https://tu.mianyazuju.com/2026/08/10/b05df3cf-5fcd-471a-976a-f73c41abf1e8.jpg\"]', 89.00, 129.00, 200, 890, 1, '新品', 'FuRyu', 'Q版景品（H约100mm）', NULL, '<p>Q版炭治郎景品系列，适合桌面摆放。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/62558325-2ef1-470d-ba97-dfecbdb1a68c.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/e9de8bae-c48b-4900-aca6-4649917f70bd.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/b05df3cf-5fcd-471a-976a-f73c41abf1e8.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 95, NULL, NULL, '2026-07-17 15:52:57', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (12, '海贼王 路飞 景品手办', 'prize', 'https://tu.mianyazuju.com/2026/08/10/b3136694-0bb7-4468-bc37-c07a363d0de1.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/b3136694-0bb7-4468-bc37-c07a363d0de1.jpg\",\"https://tu.mianyazuju.com/2026/08/10/11ded631-ec6c-4b8f-927d-cb955f5ecd43.jpg\",\"https://tu.mianyazuju.com/2026/08/10/12dc376b-d2f9-4b41-bf64-a5816c8c9a36.jpg\"]', 59.00, 79.00, 150, 1200, 1, NULL, 'FuRyu', '景品手办（H约120mm）', NULL, '<p>一番赏同款路飞景品手办，现货发售。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/b3136694-0bb7-4468-bc37-c07a363d0de1.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/11ded631-ec6c-4b8f-927d-cb955f5ecd43.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/12dc376b-d2f9-4b41-bf64-a5816c8c9a36.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 100, NULL, NULL, '2026-07-17 15:52:57', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (13, '机动战士 机甲拼装模型', 'mecha', 'https://tu.mianyazuju.com/2026/08/10/d1abb2e5-3418-4ef3-96a8-2a1fb2771882.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/d1abb2e5-3418-4ef3-96a8-2a1fb2771882.jpg\",\"https://tu.mianyazuju.com/2026/08/10/4ba06c78-be19-4764-acc5-bec856f8ef64.jpg\",\"https://tu.mianyazuju.com/2026/08/10/c17e9e41-16a4-4113-82cf-77ff7a4473cf.jpg\"]', 168.00, 228.00, 59, 431, 1, '预售', '万代 Bandai', '拼装模型（H约180mm）', NULL, '<p>机甲拼装模型，需自行拼装，含水贴与说明书。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/d1abb2e5-3418-4ef3-96a8-2a1fb2771882.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/4ba06c78-be19-4764-acc5-bec856f8ef64.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/c17e9e41-16a4-4113-82cf-77ff7a4473cf.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 100, NULL, NULL, '2026-07-17 15:52:57', '2026-08-25 13:50:30');
INSERT INTO `tb_mall_goods` VALUES (14, '潮流萌物 盲盒单盒', 'cute', 'https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg\",\"https://tu.mianyazuju.com/2026/08/10/ef098f23-1ac2-4e1e-b7e5-b97a82f62ed0.jpg\",\"https://tu.mianyazuju.com/2026/08/10/e329eaf6-272c-4922-8d3e-249c9db57f8c.jpg\"]', 39.00, 49.00, 300, 2100, 1, '热卖', '泡泡玛特 POP MART', '盲盒单盒（H约70mm）', NULL, '<p>潮流盲盒单盒，随机款式，拆盒后不支持退换。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ef098f23-1ac2-4e1e-b7e5-b97a82f62ed0.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/e329eaf6-272c-4922-8d3e-249c9db57f8c.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 100, NULL, NULL, '2026-07-17 15:52:57', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (15, '周边 亚克力立牌套装', 'peripheral', 'https://tu.mianyazuju.com/2026/08/10/688584fe-eb24-4fab-a04c-c7c804a39ae6.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/688584fe-eb24-4fab-a04c-c7c804a39ae6.jpg\",\"https://tu.mianyazuju.com/2026/08/10/abe3964e-3687-48be-aa47-9dfcf177a66c.jpg\",\"https://tu.mianyazuju.com/2026/08/10/a7c8d696-c08c-4668-ab93-09c9212f05a0.jpg\"]', 29.90, 39.90, 500, 760, 1, NULL, 'UP Art STUDIO', '亚克力立牌（H约150mm）', NULL, '<p>高清印刷亚克力立牌套装，含支架。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/688584fe-eb24-4fab-a04c-c7c804a39ae6.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/abe3964e-3687-48be-aa47-9dfcf177a66c.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/a7c8d696-c08c-4668-ab93-09c9212f05a0.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 100, NULL, NULL, '2026-07-17 15:52:57', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (137, '咒术回战 五条悟 1/8 手办', 'figure', 'https://tu.mianyazuju.com/2026/08/10/348505fa-a78d-4a67-a036-2c9831c91933.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/348505fa-a78d-4a67-a036-2c9831c91933.jpg\",\"https://tu.mianyazuju.com/2026/08/10/ec93bb00-3e23-41ea-8367-d24c6bcd00d3.jpg\",\"https://tu.mianyazuju.com/2026/08/10/c5cf8b59-1d92-439e-ae90-857bc10302d5.jpg\"]', 459.00, 599.00, 45, 312, 1, '预售', 'Alter', '1/8 比例（H约220mm）', NULL, '<p>咒术回战五条悟 1/8 比例手办，精细面部涂装。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/348505fa-a78d-4a67-a036-2c9831c91933.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ec93bb00-3e23-41ea-8367-d24c6bcd00d3.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/c5cf8b59-1d92-439e-ae90-857bc10302d5.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 90, NULL, NULL, '2026-08-05 14:41:10', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (138, '原神 雷电将军 1/7 手办', 'figure', 'https://tu.mianyazuju.com/2026/08/10/d103895b-ace0-4691-a870-7a9c063a6b20.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/d103895b-ace0-4691-a870-7a9c063a6b20.jpg\",\"https://tu.mianyazuju.com/2026/08/10/049c7013-909a-41aa-831a-0973cb68284f.jpg\",\"https://tu.mianyazuju.com/2026/08/10/0f30d5e7-0b48-436c-b607-711c1ef3098d.jpg\"]', 699.00, 899.00, 35, 188, 1, '热卖', 'Myethos', '1/7 比例（H约240mm）', NULL, '<p>原神雷电将军主题手办，含武器与特效底座。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/d103895b-ace0-4691-a870-7a9c063a6b20.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/049c7013-909a-41aa-831a-0973cb68284f.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/0f30d5e7-0b48-436c-b607-711c1ef3098d.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 85, NULL, NULL, '2026-08-05 14:41:10', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (139, 'EVA 初号机 战斗姿态 雕像', 'figure', 'https://tu.mianyazuju.com/2026/08/10/ade26e2e-fe93-4d2e-9f4a-b39a559ca4aa.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/ade26e2e-fe93-4d2e-9f4a-b39a559ca4aa.jpg\",\"https://tu.mianyazuju.com/2026/08/10/542873c3-9f86-4fec-9b7f-0146748b5630.jpg\",\"https://tu.mianyazuju.com/2026/08/10/40770906-0dbb-4c23-a625-1ad20f845655.jpg\"]', 899.00, 1199.00, 20, 96, 1, NULL, 'UP Art STUDIO', '雕像（H约300mm）', NULL, '<p>EVA 初号机战斗姿态 PVC 雕像，收藏级展示。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ade26e2e-fe93-4d2e-9f4a-b39a559ca4aa.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/542873c3-9f86-4fec-9b7f-0146748b5630.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/40770906-0dbb-4c23-a625-1ad20f845655.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 80, NULL, NULL, '2026-08-05 14:41:10', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (140, '高达 RG 自由高达 拼装', 'mecha', 'https://tu.mianyazuju.com/2026/08/10/923236c7-0acf-4526-bd0a-dd271f508e90.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/923236c7-0acf-4526-bd0a-dd271f508e90.jpg\",\"https://tu.mianyazuju.com/2026/08/10/5127e31f-8134-456f-8e91-1a94dfc6fdb4.jpg\",\"https://tu.mianyazuju.com/2026/08/10/e8155838-58a0-477d-a1f9-7b77b322da4f.jpg\"]', 198.00, 268.00, 55, 520, 1, '热卖', '万代 Bandai', 'RG 拼装（H约130mm）', NULL, '<p>RG 自由高达拼装模型，高可动骨架，附贴纸。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/923236c7-0acf-4526-bd0a-dd271f508e90.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/5127e31f-8134-456f-8e91-1a94dfc6fdb4.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/e8155838-58a0-477d-a1f9-7b77b322da4f.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 95, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (141, '变形金刚 擎天柱 拼装模型', 'mecha', 'https://tu.mianyazuju.com/2026/08/10/c623f5e8-aea6-4bd4-b947-cd340a164148.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/c623f5e8-aea6-4bd4-b947-cd340a164148.jpg\",\"https://tu.mianyazuju.com/2026/08/10/2cfa2d43-9b54-4369-9015-5318c79b3116.jpg\",\"https://tu.mianyazuju.com/2026/08/10/2ac14fd9-a32c-47a0-b5a9-9abdd11881f2.jpg\"]', 258.00, 328.00, 40, 275, 1, '新品', '万代 Bandai', '拼装模型（H约180mm）', NULL, '<p>变形金刚擎天柱拼装模型，可变形展示。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/c623f5e8-aea6-4bd4-b947-cd340a164148.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/2cfa2d43-9b54-4369-9015-5318c79b3116.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/2ac14fd9-a32c-47a0-b5a9-9abdd11881f2.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 90, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (142, '泡泡玛特 SKULLPANDA 盲盒', 'cute', 'https://tu.mianyazuju.com/2026/08/10/ffd8c7e8-b94e-4e10-b247-9afcefed4152.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/ffd8c7e8-b94e-4e10-b247-9afcefed4152.jpg\",\"https://tu.mianyazuju.com/2026/08/10/e96ca853-9d3d-4ada-ab00-405f53395c74.jpg\",\"https://tu.mianyazuju.com/2026/08/10/86c20f2b-3e04-472e-8635-f9d491f388f2.jpg\"]', 59.00, 69.00, 250, 1680, 1, '新品', '泡泡玛特 POP MART', '盲盒单盒（H约70mm）', NULL, '<p>SKULLPANDA 系列盲盒，隐藏款概率约 1/144。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ffd8c7e8-b94e-4e10-b247-9afcefed4152.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/e96ca853-9d3d-4ada-ab00-405f53395c74.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/86c20f2b-3e04-472e-8635-f9d491f388f2.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 95, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (143, '三丽鸥 库洛米 萌趣公仔', 'cute', 'https://tu.mianyazuju.com/2026/08/10/f34e225d-a8e3-4062-b392-373dd1fc3c72.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/f34e225d-a8e3-4062-b392-373dd1fc3c72.jpg\",\"https://tu.mianyazuju.com/2026/08/10/f23b61e0-ce9a-4440-a795-115620cab3ee.jpg\",\"https://tu.mianyazuju.com/2026/08/10/71c81448-b41f-4749-b3b0-004f1cfdca50.jpg\"]', 79.00, 99.00, 180, 920, 1, NULL, '三丽鸥 Sanrio', '毛绒公仔（H约200mm）', NULL, '<p>三丽鸥库洛米毛绒公仔，柔软面料，适合送礼。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/f34e225d-a8e3-4062-b392-373dd1fc3c72.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/f23b61e0-ce9a-4440-a795-115620cab3ee.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/71c81448-b41f-4749-b3b0-004f1cfdca50.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 90, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (144, '火影忍者 鸣人 景品手办', 'prize', 'https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg\",\"https://tu.mianyazuju.com/2026/08/10/29ccb955-cdea-4885-994a-6c1788b07399.jpg\",\"https://tu.mianyazuju.com/2026/08/10/7ed03e31-cb60-4488-b753-2b41dfdbd35b.jpg\"]', 69.00, 89.00, 127, 983, 1, '热卖', 'FuRyu', '景品手办（H约120mm）', NULL, '<p>火影忍者漩涡鸣人景品手办，经典造型。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/29ccb955-cdea-4885-994a-6c1788b07399.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/7ed03e31-cb60-4488-b753-2b41dfdbd35b.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 95, NULL, NULL, '2026-08-05 14:41:11', '2026-08-11 13:14:20');
INSERT INTO `tb_mall_goods` VALUES (145, '鬼灭之刃 祢豆子 一番赏款', 'prize', 'https://tu.mianyazuju.com/2026/08/10/9090f169-dc02-4764-9e4e-b648090e32c7.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/9090f169-dc02-4764-9e4e-b648090e32c7.jpg\",\"https://tu.mianyazuju.com/2026/08/10/6149d113-0272-4409-be75-13a62019aca2.jpg\",\"https://tu.mianyazuju.com/2026/08/10/d8bfd87e-408e-4cfb-a4e7-3e2d0ddc7b73.jpg\"]', 49.00, 69.00, 160, 1100, 1, '新品', 'MegaHouse', '景品手办（H约120mm）', NULL, '<p>鬼灭之刃祢豆子一番赏同款景品，限量现货。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/9090f169-dc02-4764-9e4e-b648090e32c7.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/6149d113-0272-4409-be75-13a62019aca2.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/d8bfd87e-408e-4cfb-a4e7-3e2d0ddc7b73.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 90, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (146, '原神 角色亚克力立牌', 'peripheral', 'https://tu.mianyazuju.com/2026/08/10/507777b3-3f08-438b-8659-80d70b9c2ff8.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/507777b3-3f08-438b-8659-80d70b9c2ff8.jpg\",\"https://tu.mianyazuju.com/2026/08/10/9c992f9e-8245-4c4b-9b3e-064a1c3340ea.jpg\",\"https://tu.mianyazuju.com/2026/08/10/41d3aa3a-a5eb-459e-9a5f-c2c62113c1f1.jpg\"]', 35.00, 45.00, 420, 640, 1, '热卖', 'Myethos', '亚克力立牌（H约150mm）', NULL, '<p>原神角色亚克力立牌，双面高清彩印。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/507777b3-3f08-438b-8659-80d70b9c2ff8.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/9c992f9e-8245-4c4b-9b3e-064a1c3340ea.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/41d3aa3a-a5eb-459e-9a5f-c2c62113c1f1.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 95, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (147, '动漫徽章 收藏套装', 'peripheral', 'https://tu.mianyazuju.com/2026/08/10/655a987e-6701-4bde-928b-25a3dc613da8.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/655a987e-6701-4bde-928b-25a3dc613da8.jpg\",\"https://tu.mianyazuju.com/2026/08/10/466c8bb8-0900-449d-ab26-77cbf55a419a.jpg\",\"https://tu.mianyazuju.com/2026/08/10/6eae7928-6692-4633-b8b3-458639d49653.jpg\"]', 19.90, 29.90, 600, 880, 1, NULL, 'UP Art STUDIO', '徽章套装（直径约58mm）', NULL, '<p>动漫主题徽章收藏套装，金属材质，附收纳盒。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/655a987e-6701-4bde-928b-25a3dc613da8.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/466c8bb8-0900-449d-ab26-77cbf55a419a.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/6eae7928-6692-4633-b8b3-458639d49653.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 90, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');
INSERT INTO `tb_mall_goods` VALUES (148, '钥匙扣 挂件 套装', 'peripheral', 'https://tu.mianyazuju.com/2026/08/10/ed28a869-3c83-415e-8c64-e95be3f6c7d1.jpg', '[\"https://tu.mianyazuju.com/2026/08/10/ed28a869-3c83-415e-8c64-e95be3f6c7d1.jpg\",\"https://tu.mianyazuju.com/2026/08/10/5f231725-17d9-46fd-91e6-f0f5fc960056.jpg\",\"https://tu.mianyazuju.com/2026/08/10/b774d0c9-964f-453e-9ad2-eb3c47536ea9.jpg\"]', 25.00, 35.00, 550, 720, 1, '新品', 'UP Art STUDIO', '钥匙扣挂件（H约80mm）', NULL, '<p>动漫主题钥匙扣挂件套装，多款可选。</p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/ed28a869-3c83-415e-8c64-e95be3f6c7d1.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/5f231725-17d9-46fd-91e6-f0f5fc960056.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p><p><img src=\"https://tu.mianyazuju.com/2026/08/10/b774d0c9-964f-453e-9ad2-eb3c47536ea9.jpg\" style=\"max-width:100%;display:block;margin:12px auto;\" alt=\"商品详情图\"/></p>', NULL, 1, 85, NULL, NULL, '2026-08-05 14:41:11', '2026-08-10 14:54:11');

-- ----------------------------
-- Table structure for tb_mall_order
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_order`;
CREATE TABLE `tb_mall_order`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_id` bigint(0) NOT NULL,
  `goods_id` bigint(0) NOT NULL,
  `goods_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `goods_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `price` decimal(10, 2) NOT NULL,
  `quantity` int(0) NULL DEFAULT 1,
  `goods_amount` decimal(10, 2) NOT NULL,
  `freight_amount` decimal(10, 2) NULL DEFAULT NULL,
  `plus_coin_used` decimal(12, 2) NOT NULL COMMENT '璁㈠崟娑堣?PLUS甯',
  `plus_coin_deduct` decimal(10, 2) NOT NULL COMMENT 'PLUS甯佹姷鎵ｉ噾棰',
  `coupon_amount` decimal(10, 2) NULL DEFAULT NULL,
  `pay_amount` decimal(10, 2) NOT NULL,
  `coupon_id` bigint(0) NULL DEFAULT NULL,
  `delivery_type` tinyint(0) NULL DEFAULT 1 COMMENT '1快递 2入赏袋',
  `address_snapshot` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pay_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pay_time` datetime(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0待支付 1待发货 2已发货 3已完成 4已取消 5售后中 6已退款',
  `ship_time` datetime(0) NULL DEFAULT NULL,
  `express_company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流公司',
  `express_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `finish_time` datetime(0) NULL DEFAULT NULL,
  `ship_remind_count` int(0) NOT NULL DEFAULT 0 COMMENT '鐢ㄦ埛鎻愰啋鍙戣揣娆℃暟',
  `ship_remind_time` datetime(0) NULL DEFAULT NULL COMMENT '鏈?繎鎻愰啋鍙戣揣鏃堕棿',
  `transaction_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_mall_order_no`(`order_no`) USING BTREE,
  INDEX `idx_mall_order_user_id`(`user_id`) USING BTREE,
  INDEX `idx_mall_order_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 146 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_order
-- ----------------------------

-- ----------------------------
-- Table structure for tb_mall_order_log
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_order_log`;
CREATE TABLE `tb_mall_order_log`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(0) NOT NULL,
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `from_status` tinyint(0) NULL DEFAULT NULL,
  `to_status` tinyint(0) NOT NULL,
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_mall_order_log_order_id`(`order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 326 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单状态流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_order_log
-- ----------------------------

-- ----------------------------
-- Table structure for tb_mall_refund
-- ----------------------------
DROP TABLE IF EXISTS `tb_mall_refund`;
CREATE TABLE `tb_mall_refund`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `refund_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '售后单号',
  `order_id` bigint(0) NOT NULL COMMENT '商城订单 ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商城订单号',
  `user_id` bigint(0) NOT NULL COMMENT '申请用户 ID',
  `goods_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品名称快照',
  `refund_amount` decimal(10, 2) NOT NULL COMMENT '申请退款金额',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '售后原因',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '问题描述',
  `image_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '凭证图片 JSON 数组',
  `order_status_before` tinyint(0) NOT NULL COMMENT '申请前订单状态',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0待审核 1已同意 2已拒绝 3已退款',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核备注',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `refund_time` datetime(0) NULL DEFAULT NULL COMMENT '退款完成时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_mall_refund_no`(`refund_no`) USING BTREE,
  INDEX `idx_mall_refund_order_id`(`order_id`) USING BTREE,
  INDEX `idx_mall_refund_user_id`(`user_id`) USING BTREE,
  INDEX `idx_mall_refund_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城售后申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_mall_refund
-- ----------------------------

-- ----------------------------
-- Table structure for tb_plus_coin_ledger
-- ----------------------------
DROP TABLE IF EXISTS `tb_plus_coin_ledger`;
CREATE TABLE `tb_plus_coin_ledger`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `direction` tinyint(0) NOT NULL COMMENT '1收入 2支出',
  `amount` decimal(12, 2) NOT NULL,
  `biz_type` tinyint(0) NULL DEFAULT NULL,
  `biz_id` bigint(0) NULL DEFAULT NULL,
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_plus_coin_ledger_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 98 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS币流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_plus_coin_ledger
-- ----------------------------

-- ----------------------------
-- Table structure for tb_prize_fan_box
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_fan_box`;
CREATE TABLE `tb_prize_fan_box`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `pack_id` bigint(0) NOT NULL,
  `box_no` int(0) NOT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0进行中 1已抽完',
  `enabled` tinyint(0) NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `cover_image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '箱封面图',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_prize_fan_box_pack_id`(`pack_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '一番赏箱' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_fan_box
-- ----------------------------

-- ----------------------------
-- Table structure for tb_prize_fan_draw_tier
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_fan_draw_tier`;
CREATE TABLE `tb_prize_fan_draw_tier`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `pack_id` bigint(0) NOT NULL COMMENT '套系ID',
  `draw_count` int(0) NOT NULL COMMENT '抽数，0表示ALL档',
  `price` decimal(10, 2) NOT NULL COMMENT '该档位价格',
  `visible` tinyint(0) NOT NULL DEFAULT 1 COMMENT '0隐藏 1显示',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fan_draw_tier_pack_count`(`pack_id`, `draw_count`) USING BTREE,
  INDEX `idx_fan_draw_tier_pack_id`(`pack_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '一番赏抽数档位' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_fan_draw_tier
-- ----------------------------

-- ----------------------------
-- Table structure for tb_prize_fan_item
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_fan_item`;
CREATE TABLE `tb_prize_fan_item`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `box_id` bigint(0) NOT NULL,
  `grade` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `total_qty` int(0) NULL DEFAULT 0,
  `remain_qty` int(0) NULL DEFAULT 0,
  `is_gift` tinyint(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_prize_fan_item_box_id`(`box_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 182 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '一番赏箱内奖品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_fan_item
-- ----------------------------
INSERT INTO `tb_prize_fan_item` VALUES (107, 8, 'A', 'A赏 路飞 五档尼卡', 'https://tu.mianyazuju.com/2026/08/25/11d03900-64aa-4a97-95bd-ffda0b47e398.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (108, 8, 'B', 'B赏 索隆 三刀流', 'https://tu.mianyazuju.com/2026/08/25/e8ae2d7c-ac99-4e39-8696-24884e308c35.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (109, 8, 'C', 'C赏 娜美 天气棒', 'https://tu.mianyazuju.com/2026/08/25/a06f56f7-8e9f-4348-92bf-fd5e1690b262.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (110, 8, 'D', 'D赏 山治 恶魔风脚', 'https://tu.mianyazuju.com/2026/08/25/94244421-456e-4776-a984-3889a8412dfa.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (111, 8, 'Last', 'Last赏 路飞 特大版', 'https://tu.mianyazuju.com/2026/08/25/53fa6534-88f2-4275-b7c4-497548b4140e.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (112, 13, 'A', 'A赏 路飞 四档蛇人', 'https://tu.mianyazuju.com/2026/08/10/b3136694-0bb7-4468-bc37-c07a363d0de1.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (113, 13, 'B', 'B赏 索隆 阎魔刀', 'https://tu.mianyazuju.com/2026/08/25/e8ae2d7c-ac99-4e39-8696-24884e308c35.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (114, 13, 'C', 'C赏 乔巴 樱花变', 'https://tu.mianyazuju.com/2026/08/10/f34e225d-a8e3-4062-b392-373dd1fc3c72.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (115, 13, 'D', 'D赏 罗宾 百花缭乱', 'https://tu.mianyazuju.com/2026/08/10/688584fe-eb24-4fab-a04c-c7c804a39ae6.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (116, 13, 'Last', 'Last赏 艾斯 火拳特典', 'https://tu.mianyazuju.com/2026/08/25/53fa6534-88f2-4275-b7c4-497548b4140e.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (117, 20, 'A', 'A赏 路飞 三档巨人', 'https://tu.mianyazuju.com/2026/08/25/11d03900-64aa-4a97-95bd-ffda0b47e398.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (118, 20, 'B', 'B赏 索隆 和之国', 'https://tu.mianyazuju.com/2026/08/10/d1abb2e5-3418-4ef3-96a8-2a1fb2771882.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (119, 20, 'C', 'C赏 娜美 和之国装', 'https://tu.mianyazuju.com/2026/08/25/a06f56f7-8e9f-4348-92bf-fd5e1690b262.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (120, 20, 'D', 'D赏 弗兰奇 激光炮', 'https://tu.mianyazuju.com/2026/08/10/923236c7-0acf-4526-bd0a-dd271f508e90.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (121, 20, 'Last', 'Last赏 香克斯 四皇版', 'https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (122, 9, 'A', 'A赏 艾伦 进击巨人', 'https://tu.mianyazuju.com/2026/08/25/1ce36b07-cf68-4a53-abad-2a6ae62ce41f.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (123, 9, 'B', 'B赏 利威尔 兵长', 'https://tu.mianyazuju.com/2026/08/25/1fee5ee9-905d-4843-b70e-113c01986ed0.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (124, 9, 'C', 'C赏 三笠 立体机动', 'https://tu.mianyazuju.com/2026/08/25/e9bbeb1c-ed4c-484e-95c7-032007aa0fa7.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (125, 9, 'D', 'D赏 阿尔敏 超大型', 'https://tu.mianyazuju.com/2026/08/25/801d6e14-4cf3-45cd-8a33-1a6e0af427e8.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (126, 9, 'Last', 'Last赏 艾伦 始祖巨人', 'https://tu.mianyazuju.com/2026/08/25/0be5263f-ae32-48e4-8985-5206c24aec80.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (127, 14, 'A', 'A赏 艾伦 地鸣态', 'https://tu.mianyazuju.com/2026/08/25/1ce36b07-cf68-4a53-abad-2a6ae62ce41f.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (128, 14, 'B', 'B赏 利威尔 旋转斩', 'https://tu.mianyazuju.com/2026/08/25/1fee5ee9-905d-4843-b70e-113c01986ed0.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (129, 14, 'C', 'C赏 三笠 阿克曼', 'https://tu.mianyazuju.com/2026/08/10/62558325-2ef1-470d-ba97-dfecbdb1a68c.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (130, 14, 'D', 'D赏 韩吉 调查团长', 'https://tu.mianyazuju.com/2026/08/10/348505fa-a78d-4a67-a036-2c9831c91933.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (131, 14, 'Last', 'Last赏 尤弥尔 始祖', 'https://tu.mianyazuju.com/2026/08/25/0be5263f-ae32-48e4-8985-5206c24aec80.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (132, 21, 'A', 'A赏 艾伦 少年期', 'https://tu.mianyazuju.com/2026/08/10/ebc228ad-b6b6-4fd8-8659-04f9e06bad0e.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (133, 21, 'B', 'B赏 利威尔 地下街', 'https://tu.mianyazuju.com/2026/08/10/c623f5e8-aea6-4bd4-b947-cd340a164148.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (134, 21, 'C', 'C赏 三笠 围巾版', 'https://tu.mianyazuju.com/2026/08/25/e9bbeb1c-ed4c-484e-95c7-032007aa0fa7.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (135, 21, 'D', 'D赏 阿尔敏 调查兵团', 'https://tu.mianyazuju.com/2026/08/10/507777b3-3f08-438b-8659-80d70b9c2ff8.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (136, 21, 'Last', 'Last赏 吉克 兽之巨人', 'https://tu.mianyazuju.com/2026/08/25/801d6e14-4cf3-45cd-8a33-1a6e0af427e8.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (137, 10, 'A', 'A赏 阿尼亚 读心术', 'https://tu.mianyazuju.com/2026/08/25/719f7a67-5517-455b-bfba-33042a4fd803.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (138, 10, 'B', 'B赏 约尔 荆棘公主', 'https://tu.mianyazuju.com/2026/08/25/5e8e465a-7c91-4da3-b5bc-bacb215ba9b7.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (139, 10, 'C', 'C赏 黄昏 劳埃德', 'https://tu.mianyazuju.com/2026/08/25/74c89dae-1620-4ce5-b7f0-8d1d4f365793.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (140, 10, 'D', 'D赏 邦德 预知犬', 'https://tu.mianyazuju.com/2026/08/25/66a24043-7b3b-425f-9304-100962a5fe49.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (141, 10, 'Last', 'Last赏 阿尼亚 全家福', 'https://tu.mianyazuju.com/2026/08/25/83672b33-2868-4487-a692-0faceb55eea4.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (142, 15, 'A', 'A赏 阿尼亚 花生脸', 'https://tu.mianyazuju.com/2026/08/25/719f7a67-5517-455b-bfba-33042a4fd803.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (143, 15, 'B', 'B赏 约尔 战斗服', 'https://tu.mianyazuju.com/2026/08/25/5e8e465a-7c91-4da3-b5bc-bacb215ba9b7.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (144, 15, 'C', 'C赏 黄昏 任务装', 'https://tu.mianyazuju.com/2026/08/10/9090f169-dc02-4764-9e4e-b648090e32c7.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (145, 15, 'D', 'D赏 邦德 学院版', 'https://tu.mianyazuju.com/2026/08/10/ffd8c7e8-b94e-4e10-b247-9afcefed4152.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (146, 15, 'Last', 'Last赏 福杰 一家', 'https://tu.mianyazuju.com/2026/08/25/83672b33-2868-4487-a692-0faceb55eea4.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (147, 22, 'A', 'A赏 阿尼亚 学院服', 'https://tu.mianyazuju.com/2026/08/10/4889aad1-385f-460e-8c29-7164970cf77b.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (148, 22, 'B', 'B赏 约尔 晚宴礼服', 'https://tu.mianyazuju.com/2026/08/10/d103895b-ace0-4691-a870-7a9c063a6b20.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (149, 22, 'C', 'C赏 黄昏 西装版', 'https://tu.mianyazuju.com/2026/08/25/74c89dae-1620-4ce5-b7f0-8d1d4f365793.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (150, 22, 'D', 'D赏 邦德 间谍装', 'https://tu.mianyazuju.com/2026/08/25/66a24043-7b3b-425f-9304-100962a5fe49.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (151, 22, 'Last', 'Last赏 阿尼亚 哇库哇库', 'https://tu.mianyazuju.com/2026/08/10/655a987e-6701-4bde-928b-25a3dc613da8.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (152, 11, 'A', 'A赏 初号机 觉醒', 'https://tu.mianyazuju.com/2026/08/25/c5393903-048c-42b4-829d-b5f0f3f75c8b.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (153, 11, 'B', 'B赏 二号机 战斗', 'https://tu.mianyazuju.com/2026/08/25/7339b64d-5364-4042-82e0-c4cf97fad90b.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (154, 11, 'C', 'C赏 绫波丽 零号', 'https://tu.mianyazuju.com/2026/08/25/c2471fe7-2ac3-4ebb-9ab6-1cf0a72077bf.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (155, 11, 'D', 'D赏 明日香 二号', 'https://tu.mianyazuju.com/2026/08/25/b7a477b2-cc39-4f59-a5e1-981c6856ef67.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (156, 11, 'Last', 'Last赏 初号机 特典', 'https://tu.mianyazuju.com/2026/08/25/e5fefd53-a012-4f62-b4e9-2b4ea7c8559e.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (157, 16, 'A', 'A赏 初号机 暴走', 'https://tu.mianyazuju.com/2026/08/10/ade26e2e-fe93-4d2e-9f4a-b39a559ca4aa.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (158, 16, 'B', 'B赏 二号机 兽化', 'https://tu.mianyazuju.com/2026/08/25/7339b64d-5364-4042-82e0-c4cf97fad90b.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (159, 16, 'C', 'C赏 绫波丽 微笑', 'https://tu.mianyazuju.com/2026/08/25/c2471fe7-2ac3-4ebb-9ab6-1cf0a72077bf.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (160, 16, 'D', 'D赏 明日香 战斗服', 'https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (161, 16, 'Last', 'Last赏 零号机 原型', 'https://tu.mianyazuju.com/2026/08/25/e5fefd53-a012-4f62-b4e9-2b4ea7c8559e.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (162, 23, 'A', 'A赏 初号机 临战', 'https://tu.mianyazuju.com/2026/08/25/c5393903-048c-42b4-829d-b5f0f3f75c8b.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (163, 23, 'B', 'B赏 二号机 改', 'https://tu.mianyazuju.com/2026/08/10/923236c7-0acf-4526-bd0a-dd271f508e90.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (164, 23, 'C', 'C赏 绫波丽 制服', 'https://tu.mianyazuju.com/2026/08/10/ed28a869-3c83-415e-8c64-e95be3f6c7d1.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (165, 23, 'D', 'D赏 明日香  plugsuit', 'https://tu.mianyazuju.com/2026/08/25/b7a477b2-cc39-4f59-a5e1-981c6856ef67.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (166, 23, 'Last', 'Last赏 渚薰 使徒', 'https://tu.mianyazuju.com/2026/08/10/655a987e-6701-4bde-928b-25a3dc613da8.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (167, 12, 'A', 'A赏 皮卡丘 大师球', 'https://tu.mianyazuju.com/2026/08/25/a93bd747-20ae-46e2-8c35-04e2646a1fd0.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (168, 12, 'B', 'B赏 喷火龙 进化', 'https://tu.mianyazuju.com/2026/08/25/0b54236a-454f-4ed3-af68-a7ae8f111ae3.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (169, 12, 'C', 'C赏 妙蛙花 超进化', 'https://tu.mianyazuju.com/2026/08/25/9d301cda-0470-45b8-8e84-0ea50c596d59.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (170, 12, 'D', 'D赏 水箭龟 火箭炮', 'https://tu.mianyazuju.com/2026/08/25/f428fa51-750d-4233-8e44-6a7fbcd8789e.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (171, 12, 'Last', 'Last赏 皮卡丘 限定大娃', 'https://tu.mianyazuju.com/2026/08/25/ce2351a1-a6e2-4698-8afc-637b8b6a87e3.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (172, 17, 'A', 'A赏 皮卡丘 闪色', 'https://tu.mianyazuju.com/2026/08/25/a93bd747-20ae-46e2-8c35-04e2646a1fd0.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (173, 17, 'B', 'B赏 喷火龙 暗黑', 'https://tu.mianyazuju.com/2026/08/25/0b54236a-454f-4ed3-af68-a7ae8f111ae3.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (174, 17, 'C', 'C赏 妙蛙花 巨型', 'https://tu.mianyazuju.com/2026/08/25/9d301cda-0470-45b8-8e84-0ea50c596d59.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (175, 17, 'D', 'D赏 水箭龟 加农', 'https://tu.mianyazuju.com/2026/08/25/f428fa51-750d-4233-8e44-6a7fbcd8789e.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (176, 17, 'Last', 'Last赏 伊布 全家桶', 'https://tu.mianyazuju.com/2026/08/10/f34e225d-a8e3-4062-b392-373dd1fc3c72.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (177, 24, 'A', 'A赏 皮卡丘 帽子版', 'https://tu.mianyazuju.com/2026/08/25/ce2351a1-a6e2-4698-8afc-637b8b6a87e3.jpg', 2, 2, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (178, 24, 'B', 'B赏 喷火龙 飞行', 'https://tu.mianyazuju.com/2026/08/10/c623f5e8-aea6-4bd4-b947-cd340a164148.jpg', 3, 3, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (179, 24, 'C', 'C赏 妙蛙花 阳光', 'https://tu.mianyazuju.com/2026/08/25/9d301cda-0470-45b8-8e84-0ea50c596d59.jpg', 5, 5, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (180, 24, 'D', 'D赏 水箭龟 装甲', 'https://tu.mianyazuju.com/2026/08/10/ffd8c7e8-b94e-4e10-b247-9afcefed4152.jpg', 8, 8, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');
INSERT INTO `tb_prize_fan_item` VALUES (181, 24, 'Last', 'Last赏 超梦 限定', 'https://tu.mianyazuju.com/2026/08/10/d6eda237-6b8c-40a5-bab8-5d68f659381b.jpg', 1, 1, 0, '2026-08-25 17:59:57', '2026-08-25 17:59:57');

-- ----------------------------
-- Table structure for tb_prize_fan_pack
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_fan_pack`;
CREATE TABLE `tb_prize_fan_pack`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `box_count` int(0) NULL DEFAULT 1,
  `price_single` decimal(10, 2) NOT NULL,
  `all_unlock_draws` int(0) NOT NULL DEFAULT 10 COMMENT 'ALL档解锁所需累计抽数',
  `status` tinyint(0) NULL DEFAULT 1,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '一番赏套系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_fan_pack
-- ----------------------------
INSERT INTO `tb_prize_fan_pack` VALUES (4, '海贼王 一番赏 第1弹', 'https://tu.mianyazuju.com/2026/08/25/ddbbe9ee-336a-4ad2-abe3-8f0aaae20d5e.jpg', 3, 29.90, 10, 1, '2026-08-25 17:24:27', '2026-08-25 17:48:09');
INSERT INTO `tb_prize_fan_pack` VALUES (5, '进击的巨人 一番赏 第1弹', 'https://tu.mianyazuju.com/2026/08/25/3c4ff2b4-7e23-4234-9bcc-1b5d1f8478b1.jpg', 3, 29.90, 10, 1, '2026-08-25 17:24:39', '2026-08-25 17:48:09');
INSERT INTO `tb_prize_fan_pack` VALUES (6, '间谍过家家 一番赏 第1弹', 'https://tu.mianyazuju.com/2026/08/25/ec40c888-d39f-4f7f-81db-2d907d606d14.jpg', 3, 25.90, 10, 1, '2026-08-25 17:24:50', '2026-08-25 17:48:09');
INSERT INTO `tb_prize_fan_pack` VALUES (7, 'EVA 一番赏 第1弹', 'https://tu.mianyazuju.com/2026/08/25/08d28ad7-35d4-441d-b719-720677d79bed.jpg', 3, 35.90, 10, 1, '2026-08-25 17:25:00', '2026-08-25 17:48:09');
INSERT INTO `tb_prize_fan_pack` VALUES (8, '宝可梦 一番赏 第1弹', 'https://tu.mianyazuju.com/2026/08/25/e0502ad2-2a20-44b4-851d-eaee2bdd7c24.jpg', 3, 22.90, 10, 1, '2026-08-25 17:25:10', '2026-08-25 17:48:09');

-- ----------------------------
-- Table structure for tb_prize_plus_draw_tier
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_plus_draw_tier`;
CREATE TABLE `tb_prize_plus_draw_tier`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `pack_id` bigint(0) NOT NULL COMMENT '??ID',
  `draw_count` int(0) NOT NULL COMMENT '??',
  `price` decimal(10, 2) NOT NULL COMMENT '?????',
  `visible` tinyint(0) NOT NULL DEFAULT 1 COMMENT '0?? 1??',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '????????',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_plus_draw_tier_pack_count`(`pack_id`, `draw_count`) USING BTREE,
  INDEX `idx_plus_draw_tier_pack_id`(`pack_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 40 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS?????' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_plus_draw_tier
-- ----------------------------

-- ----------------------------
-- Table structure for tb_prize_plus_item
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_plus_item`;
CREATE TABLE `tb_prize_plus_item`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `pack_id` bigint(0) NOT NULL,
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `probability` decimal(8, 4) NULL DEFAULT NULL,
  `goods_type` tinyint(0) NULL DEFAULT 1,
  `stock` int(0) NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_prize_plus_item_pack_id`(`pack_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS赏奖品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_plus_item
-- ----------------------------
INSERT INTO `tb_prize_plus_item` VALUES (19, 7, '基础款', '基础款 初音未来 雪未来', 'https://tu.mianyazuju.com/2026/08/25/5357308e-6f5d-4f1c-b0ab-cc7b23e68ce0.jpg', 25.0000, 1, 999, '2026-08-25 17:23:39');
INSERT INTO `tb_prize_plus_item` VALUES (20, 7, '基础款', '基础款 初音未来 赛车女郎', 'https://tu.mianyazuju.com/2026/08/25/de751264-3dfd-4784-956d-22924ef88c75.jpg', 25.0000, 1, 999, '2026-08-25 17:23:40');
INSERT INTO `tb_prize_plus_item` VALUES (21, 7, '基础款', '基础款 初音未来 魔法未来', 'https://tu.mianyazuju.com/2026/08/25/685318fb-714f-42d3-b496-c3a8b854eee3.jpg', 20.0000, 1, 999, '2026-08-25 17:23:41');
INSERT INTO `tb_prize_plus_item` VALUES (22, 7, '隐藏款', '隐藏款 初音未来 15周年', 'https://tu.mianyazuju.com/2026/08/25/765016af-2db6-400d-a2f2-a78cf1fa0fe6.jpg', 20.0000, 1, 200, '2026-08-25 17:23:42');
INSERT INTO `tb_prize_plus_item` VALUES (23, 7, '欧皇款', '欧皇款 初音未来 1/7限定', 'https://tu.mianyazuju.com/2026/08/25/951eacca-0af0-4406-a696-5c225d981e39.jpg', 10.0000, 1, 50, '2026-08-25 17:23:42');
INSERT INTO `tb_prize_plus_item` VALUES (24, 8, '基础款', '基础款 炭治郎 战斗态', 'https://tu.mianyazuju.com/2026/08/25/f7a17064-5b5d-40ea-8c91-a5e5076c0f37.jpg', 25.0000, 1, 999, '2026-08-25 17:23:44');
INSERT INTO `tb_prize_plus_item` VALUES (25, 8, '基础款', '基础款 祢豆子 和服版', 'https://tu.mianyazuju.com/2026/08/25/f2c05c5f-e543-42c7-ae65-ea1c12a3b52b.jpg', 25.0000, 1, 999, '2026-08-25 17:23:45');
INSERT INTO `tb_prize_plus_item` VALUES (26, 8, '基础款', '基础款 我妻善逸 雷之呼吸', 'https://tu.mianyazuju.com/2026/08/25/f3e9896b-60d3-4a10-84fc-83bfe15ad389.jpg', 20.0000, 1, 999, '2026-08-25 17:23:46');
INSERT INTO `tb_prize_plus_item` VALUES (27, 8, '隐藏款', '隐藏款 炼狱杏寿郎 炎柱', 'https://tu.mianyazuju.com/2026/08/25/58f503f7-f26e-4e7d-a330-fc7d7ca2afe1.jpg', 20.0000, 1, 200, '2026-08-25 17:23:48');
INSERT INTO `tb_prize_plus_item` VALUES (28, 8, '欧皇款', '欧皇款 炭治郎 全集中', 'https://tu.mianyazuju.com/2026/08/25/c9b0986b-dd56-4c0b-b71b-e49760abe5b1.jpg', 10.0000, 1, 50, '2026-08-25 17:23:50');
INSERT INTO `tb_prize_plus_item` VALUES (29, 9, '基础款', '基础款 漩涡鸣人 螺旋丸', 'https://tu.mianyazuju.com/2026/08/25/8afbcb54-8d5d-4d34-adc2-5a0849c3f6ae.jpg', 25.0000, 1, 999, '2026-08-25 17:23:56');
INSERT INTO `tb_prize_plus_item` VALUES (30, 9, '基础款', '基础款 宇智波佐助 千鸟', 'https://tu.mianyazuju.com/2026/08/25/c92c5bc2-e2c3-44ca-a2da-e87ec29aaaef.jpg', 25.0000, 1, 999, '2026-08-25 17:23:57');
INSERT INTO `tb_prize_plus_item` VALUES (31, 9, '基础款', '基础款 旗木卡卡西 雷切', 'https://tu.mianyazuju.com/2026/08/25/d8f1d778-c374-40d6-a40f-450a4e047079.jpg', 20.0000, 1, 999, '2026-08-25 17:23:59');
INSERT INTO `tb_prize_plus_item` VALUES (32, 9, '隐藏款', '隐藏款 波风水门 四代火影', 'https://tu.mianyazuju.com/2026/08/25/a112195d-342a-4261-ba2e-778754389c5a.jpg', 20.0000, 1, 200, '2026-08-25 17:24:00');
INSERT INTO `tb_prize_plus_item` VALUES (33, 9, '欧皇款', '欧皇款 漩涡鸣人 九尾模式', 'https://tu.mianyazuju.com/2026/08/25/0d623484-4d00-4c86-afc3-cef69c8037cb.jpg', 10.0000, 1, 50, '2026-08-25 17:24:02');
INSERT INTO `tb_prize_plus_item` VALUES (34, 10, '基础款', '基础款 虎杖悠仁 领域展开', 'https://tu.mianyazuju.com/2026/08/25/e96aee1a-be5c-455d-a2d6-166279814f6b.jpg', 25.0000, 1, 999, '2026-08-25 17:24:06');
INSERT INTO `tb_prize_plus_item` VALUES (35, 10, '基础款', '基础款 伏黑惠 式神玉犬', 'https://tu.mianyazuju.com/2026/08/25/1a2e9e6a-f5fd-49a8-8852-a3778a97e9d4.jpg', 25.0000, 1, 999, '2026-08-25 17:24:07');
INSERT INTO `tb_prize_plus_item` VALUES (36, 10, '基础款', '基础款 钉崎野蔷薇 刍灵咒法', 'https://tu.mianyazuju.com/2026/08/25/c461a21c-02e4-435c-9227-41138b5c1497.jpg', 20.0000, 1, 999, '2026-08-25 17:24:08');
INSERT INTO `tb_prize_plus_item` VALUES (37, 10, '隐藏款', '隐藏款 五条悟 无量空处', 'https://tu.mianyazuju.com/2026/08/25/75a1e712-8aa9-40aa-91bf-dd176b229cb7.jpg', 20.0000, 1, 200, '2026-08-25 17:24:10');
INSERT INTO `tb_prize_plus_item` VALUES (38, 10, '欧皇款', '欧皇款 五条悟 1/7限定', 'https://tu.mianyazuju.com/2026/08/25/b2e28f31-c075-4113-88e9-2d2221e838e4.jpg', 10.0000, 1, 50, '2026-08-25 17:24:11');
INSERT INTO `tb_prize_plus_item` VALUES (39, 11, '基础款', '基础款 雷电将军 梦想一心', 'https://tu.mianyazuju.com/2026/08/25/f0e6409e-5b1a-4cb6-9c8f-f6ef35c376fa.jpg', 25.0000, 1, 999, '2026-08-25 17:24:18');
INSERT INTO `tb_prize_plus_item` VALUES (40, 11, '基础款', '基础款 甘雨 璃月仙麟', 'https://tu.mianyazuju.com/2026/08/25/0946df5a-529b-4c48-943d-c74463586559.jpg', 25.0000, 1, 999, '2026-08-25 17:24:19');
INSERT INTO `tb_prize_plus_item` VALUES (41, 11, '基础款', '基础款 胡桃 往生堂', 'https://tu.mianyazuju.com/2026/08/25/6652b279-fe40-4be0-aec6-19ae8356d34c.jpg', 20.0000, 1, 999, '2026-08-25 17:24:21');
INSERT INTO `tb_prize_plus_item` VALUES (42, 11, '隐藏款', '隐藏款 钟离 岩王帝君', 'https://tu.mianyazuju.com/2026/08/25/ca578c47-8eef-43c8-97c6-e3fc762cbb4a.jpg', 20.0000, 1, 200, '2026-08-25 17:24:22');
INSERT INTO `tb_prize_plus_item` VALUES (43, 11, '欧皇款', '欧皇款 雷电将军 1/7典藏', 'https://tu.mianyazuju.com/2026/08/25/6d79ce00-f1a5-46f9-bfa9-fbf19e98ebba.jpg', 10.0000, 1, 50, '2026-08-25 17:24:24');

-- ----------------------------
-- Table structure for tb_prize_plus_pack
-- ----------------------------
DROP TABLE IF EXISTS `tb_prize_plus_pack`;
CREATE TABLE `tb_prize_plus_pack`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `bg_image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详情页顶部背景图',
  `price_single` decimal(10, 2) NOT NULL,
  `price_five` decimal(10, 2) NULL DEFAULT NULL,
  `price_ten` decimal(10, 2) NULL DEFAULT NULL,
  `pack_type` tinyint(0) NOT NULL DEFAULT 0 COMMENT '0普通 1福利专享(PLUS币+现金)',
  `plus_coin_cost` int(0) NOT NULL DEFAULT 0 COMMENT '福利套系每抽消耗PLUS币',
  `status` tinyint(0) NULL DEFAULT 1,
  `sort` int(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS赏套系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_prize_plus_pack
-- ----------------------------
INSERT INTO `tb_prize_plus_pack` VALUES (7, '潮玩 PLUS 赏 · 初音未来', 'https://tu.mianyazuju.com/2026/08/25/5357308e-6f5d-4f1c-b0ab-cc7b23e68ce0.jpg', 'https://tu.mianyazuju.com/2026/08/25/ff2f4c9a-affd-4af3-bcfa-4822b0271dee.jpg', 19.90, 89.00, 168.00, 0, 0, 1, 500, '2026-08-25 17:23:39', '2026-08-25 17:23:39');
INSERT INTO `tb_prize_plus_pack` VALUES (8, '潮玩 PLUS 赏 · 鬼灭之刃', 'https://tu.mianyazuju.com/2026/08/25/7b75fd95-64a3-4401-8520-37a99f13080d.jpg', 'https://tu.mianyazuju.com/2026/08/25/96a98a91-b677-4536-9451-db6537dfd3f3.jpg', 19.90, 89.00, 168.00, 0, 0, 1, 490, '2026-08-25 17:23:44', '2026-08-25 17:23:43');
INSERT INTO `tb_prize_plus_pack` VALUES (9, '潮玩 PLUS 赏 · 火影忍者', 'https://tu.mianyazuju.com/2026/08/25/b4bbf0f8-8c68-4f54-bcd1-8bc680ef0a4a.jpg', 'https://tu.mianyazuju.com/2026/08/25/cc6c446a-1cba-45a9-aedb-02ef3ce34b06.jpg', 29.90, 129.00, 249.00, 0, 0, 1, 480, '2026-08-25 17:23:54', '2026-08-25 17:23:54');
INSERT INTO `tb_prize_plus_pack` VALUES (10, '潮玩 PLUS 赏 · 咒术回战', 'https://tu.mianyazuju.com/2026/08/25/f9399df2-4029-4d3f-974b-16d420c696b7.jpg', 'https://tu.mianyazuju.com/2026/08/25/47cade91-e1fb-488f-853f-95c00efa1824.jpg', 29.90, 129.00, 249.00, 0, 0, 1, 470, '2026-08-25 17:24:05', '2026-08-25 17:24:04');
INSERT INTO `tb_prize_plus_pack` VALUES (11, '潮玩 PLUS 赏 · 原神', 'https://tu.mianyazuju.com/2026/08/25/55383203-47de-40da-b6bf-ff3b7a50491b.jpg', 'https://tu.mianyazuju.com/2026/08/25/fcbfe4e9-a972-4223-abee-5360662fb098.jpg', 39.90, 169.00, 329.00, 0, 0, 1, 460, '2026-08-25 17:24:14', '2026-08-25 17:24:14');

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '头像',
  `sex` int(0) NULL DEFAULT NULL COMMENT '性别 1男 2女',
  `age` int(0) NULL DEFAULT NULL COMMENT '年龄',
  `ma_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信小程序openId',
  `mp_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信公众号openId',
  `points` int(0) NULL DEFAULT 0 COMMENT '用户积分',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '加密盐',
  `apple_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '苹果id',
  `sys_phone` int(0) NULL DEFAULT NULL COMMENT '手机类型 1安卓 2ios',
  `status` int(0) NULL DEFAULT 1 COMMENT '状态 1正常 2禁用',
  `platform` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '来源 APP 小程序  公众号',
  `cid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'app推送id',
  `is_send_msg` int(0) NULL DEFAULT NULL COMMENT '是否推送消息',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信提现图片',
  `user_type` int(0) NULL DEFAULT 0 COMMENT '用户类型 0未认证 1普通用户 2企业用户',
  `is_vip` int(0) NULL DEFAULT 0 COMMENT '是否是会员(0不是 1是)',
  `vip_end_time` datetime(0) NULL DEFAULT NULL COMMENT 'vip到期时间',
  `invitation_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '邀请码',
  `commission_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '佣金比例',
  `fei_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '非直属佣金',
  `publish_num` int(0) NULL DEFAULT 0 COMMENT '团游发布次数',
  `photo` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '背景图',
  `signature` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '个人签名',
  `inviter_user_id` bigint(0) NULL DEFAULT NULL COMMENT '邀请人用户id',
  `superior_invitation_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '上级邀请码',
  `referral_commission_rate` decimal(10, 4) NULL DEFAULT NULL COMMENT '邀请分佣比例，如0.05=5%',
  `referral_commission_rate_level2` decimal(10, 4) NULL DEFAULT NULL COMMENT '二级邀请分佣比例，如0.02=2%',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `deposit` decimal(10, 2) NULL DEFAULT NULL COMMENT '保证金',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 999935 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_address
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_address`;
CREATE TABLE `tb_user_address`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `detail` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_default` tinyint(0) NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_address_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收货地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_address
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_collection
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_collection`;
CREATE TABLE `tb_user_collection`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `target_type` tinyint(0) NOT NULL COMMENT '1商品 2PLUS 3一番赏',
  `target_id` bigint(0) NOT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_collection`(`user_id`, `target_type`, `target_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收藏' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_collection
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_coupon`;
CREATE TABLE `tb_user_coupon`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `template_id` bigint(0) NOT NULL,
  `amount` decimal(10, 2) NOT NULL,
  `threshold` decimal(10, 2) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0可用 1已用 2过期',
  `used_order_id` bigint(0) NULL DEFAULT NULL,
  `receive_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `use_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_coupon_user_id`(`user_id`) USING BTREE,
  INDEX `idx_user_coupon_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_coupon
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_plus_coin
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_plus_coin`;
CREATE TABLE `tb_user_plus_coin`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `balance` decimal(12, 2) NULL DEFAULT NULL,
  `total_income` decimal(12, 2) NULL DEFAULT NULL,
  `total_expense` decimal(12, 2) NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_plus_coin_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS币账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_plus_coin
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_plus_coin_milestone
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_plus_coin_milestone`;
CREATE TABLE `tb_user_plus_coin_milestone`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `milestone_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '里程碑标识，如 income_1000',
  `reward_type` tinyint(0) NOT NULL COMMENT '1PLUS币 2转盘次数 3优惠券',
  `reward_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_plus_coin_milestone`(`user_id`, `milestone_key`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'PLUS币累计里程碑领取记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_plus_coin_milestone
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_cdk
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_cdk`;
CREATE TABLE `tb_welfare_cdk`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `reward_type` tinyint(0) NULL DEFAULT 1,
  `reward_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `total_count` int(0) NULL DEFAULT 1,
  `used_count` int(0) NULL DEFAULT 0,
  `start_time` datetime(0) NULL DEFAULT NULL,
  `end_time` datetime(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_welfare_cdk_code`(`code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 50 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'CDK兑换码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_cdk
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_cdk_record
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_cdk_record`;
CREATE TABLE `tb_welfare_cdk_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `cdk_id` bigint(0) NOT NULL,
  `user_id` bigint(0) NOT NULL,
  `redeem_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_welfare_cdk_record_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'CDK兑换记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_cdk_record
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_house
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_house`;
CREATE TABLE `tb_welfare_house`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `intro` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `house_type` tinyint(0) NULL DEFAULT 1 COMMENT '1官方 2玩家',
  `room_type` tinyint(0) NULL DEFAULT 1 COMMENT '1鏃犲瘑鐮?2闇?瘑鐮',
  `room_password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鎴块棿瀵嗙爜锛坮oom_type=2鏃舵湁鏁堬級',
  `open_type` tinyint(0) NULL DEFAULT 1 COMMENT '1瀹氭椂寮?? 2鎵嬪姩寮??',
  `draw_time` datetime(0) NULL DEFAULT NULL COMMENT '瀹氭椂寮??鏃堕棿',
  `creator_id` bigint(0) NULL DEFAULT NULL,
  `total_value` decimal(10, 2) NULL DEFAULT NULL,
  `join_count` int(0) NULL DEFAULT 0,
  `prize_count` int(0) NULL DEFAULT 0,
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '0草稿 1进行中 2已结束',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_welfare_house_draw_time`(`status`, `open_type`, `draw_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '赏屋' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_house
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_house_join
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_house_join`;
CREATE TABLE `tb_welfare_house_join`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `house_id` bigint(0) NOT NULL,
  `user_id` bigint(0) NOT NULL,
  `is_winner` tinyint(0) NULL DEFAULT 0,
  `join_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_welfare_house_join_house_id`(`house_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 59 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '赏屋参与记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_house_join
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_house_prize
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_house_prize`;
CREATE TABLE `tb_welfare_house_prize`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `house_id` bigint(0) NOT NULL,
  `demon_item_id` bigint(0) NULL DEFAULT NULL,
  `prize_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `prize_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `winner_user_id` bigint(0) NULL DEFAULT NULL COMMENT '中奖用户ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_welfare_house_prize_house_id`(`house_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '赏屋奖品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_house_prize
-- ----------------------------

-- ----------------------------
-- Table structure for tb_welfare_task
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_task`;
CREATE TABLE `tb_welfare_task`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `icon_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务图标',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `category` tinyint(0) NOT NULL DEFAULT 2 COMMENT '1超神 2秋之日常 3每周',
  `sort_order` int(0) NOT NULL DEFAULT 0 COMMENT '同分类内排序',
  `task_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `reward_type` tinyint(0) NULL DEFAULT 1 COMMENT '1PLUS币 2转盘次数 3优惠券',
  `reward_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `daily_limit` int(0) NULL DEFAULT 1,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_welfare_task_code`(`task_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 96 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '福利任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_task
-- ----------------------------
INSERT INTO `tb_welfare_task` VALUES (8, '首次商城下单', 'https://tu.mianyazuju.com/2026/08/10/da164306-7bdb-4be8-9406-b6336af46947.jpg', '完成首笔商城订单支付', 1, 2, 'FIRST_MALL_ORDER', 1, '50', 1, '2026-07-17 15:54:41');
INSERT INTO `tb_welfare_task` VALUES (9, '首次PLUS抽奖', 'https://tu.mianyazuju.com/2026/08/10/11022725-90b1-4122-b5e4-3a54ebce0147.jpg', '完成首次PLUS赏抽奖', 1, 1, 'FIRST_PLUS_DRAW', 1, '30', 1, '2026-07-17 15:54:41');
INSERT INTO `tb_welfare_task` VALUES (10, '每日签到', 'https://tu.mianyazuju.com/2026/08/10/44c91a14-f435-4493-a015-4111ddca1fc0.jpg', '每日登录签到', 2, 1, 'DAILY_SIGN', 2, '1', 1, '2026-07-17 15:54:41');
INSERT INTO `tb_welfare_task` VALUES (95, '邀请好友', 'https://tu.mianyazuju.com/2026/08/10/b2c6fae6-6ae2-4a9a-9b6a-e6baf286bf44.jpg', '成功邀请好友注册', 1, 3, 'INVITE_FRIEND', 1, '20', 1, '2026-07-18 03:05:43');

-- ----------------------------
-- Table structure for tb_welfare_task_category
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_task_category`;
CREATE TABLE `tb_welfare_task_category`  (
  `id` tinyint(0) NOT NULL COMMENT '固定类型编号 1超神 2秋之日常 3每周',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '展示名称',
  `sort_order` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '福利任务类型（最多3种）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_task_category
-- ----------------------------
INSERT INTO `tb_welfare_task_category` VALUES (1, '超神任务', 1, '2026-08-24 14:42:16', '2026-08-24 14:42:16');
INSERT INTO `tb_welfare_task_category` VALUES (2, '秋之日常', 2, '2026-08-24 14:42:16', '2026-08-24 14:42:16');
INSERT INTO `tb_welfare_task_category` VALUES (3, '每周任务', 3, '2026-08-24 14:42:16', '2026-08-24 14:42:16');

-- ----------------------------
-- Table structure for tb_welfare_turntable_prize
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_turntable_prize`;
CREATE TABLE `tb_welfare_turntable_prize`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `turntable_type` tinyint(0) NOT NULL DEFAULT 1 COMMENT '1秋之 2超神 3每周',
  `prize_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '奖品展示图',
  `prize_type` tinyint(0) NULL DEFAULT 1,
  `prize_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `probability` decimal(8, 4) NULL DEFAULT NULL,
  `sort` int(0) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '转盘奖品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_turntable_prize
-- ----------------------------
INSERT INTO `tb_welfare_turntable_prize` VALUES (5, 'PLUS币 x88', 1, 'https://tu.mianyazuju.com/2026/08/10/2423646b-4c28-4bfe-a156-8f39c4298e4d.jpg', 1, '88', 0.5000, 1);
INSERT INTO `tb_welfare_turntable_prize` VALUES (6, 'PLUS币 x188', 1, 'https://tu.mianyazuju.com/2026/08/10/acf78ac0-8d00-45de-9b62-4e4006ef389c.jpg', 1, '188', 0.2000, 2);
INSERT INTO `tb_welfare_turntable_prize` VALUES (7, '5元优惠券', 1, 'https://tu.mianyazuju.com/2026/08/10/6ff19d4e-2ae8-4c71-b2d8-29f55e4a2e34.jpg', 2, '9', 0.2000, 3);
INSERT INTO `tb_welfare_turntable_prize` VALUES (8, 'PLUS币 x8', 1, 'https://tu.mianyazuju.com/2026/08/10/714ffe7e-21ba-4296-8978-9fd3801d1bb0.jpg', 1, '8', 0.1000, 4);

-- ----------------------------
-- Table structure for tb_welfare_turntable_type
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_turntable_type`;
CREATE TABLE `tb_welfare_turntable_type`  (
  `id` tinyint(0) NOT NULL COMMENT '固定类型编号 1秋之 2超神 3每周',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '展示名称',
  `sort_order` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '福利转盘类型（最多3种）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_turntable_type
-- ----------------------------
INSERT INTO `tb_welfare_turntable_type` VALUES (1, '秋之转盘', 1, '2026-08-24 14:42:24', '2026-08-24 14:42:24');
INSERT INTO `tb_welfare_turntable_type` VALUES (2, '超神转盘', 2, '2026-08-24 14:42:24', '2026-08-24 14:42:24');
INSERT INTO `tb_welfare_turntable_type` VALUES (3, '每周转盘', 3, '2026-08-24 14:42:24', '2026-08-24 14:42:24');

-- ----------------------------
-- Table structure for tb_welfare_user_task
-- ----------------------------
DROP TABLE IF EXISTS `tb_welfare_user_task`;
CREATE TABLE `tb_welfare_user_task`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `task_id` bigint(0) NOT NULL,
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '0未完成 1待领取 2已完成',
  `task_date` date NOT NULL,
  `complete_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_welfare_user_task`(`user_id`, `task_id`, `task_date`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 112 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户任务进度' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_welfare_user_task
-- ----------------------------

-- ----------------------------
-- Table structure for tb_win_record
-- ----------------------------
DROP TABLE IF EXISTS `tb_win_record`;
CREATE TABLE `tb_win_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `source` tinyint(0) NULL DEFAULT NULL COMMENT '1PLUS 2一番赏 3赏屋 4转盘',
  `prize_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `prize_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_win_record_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 346 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '中奖记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_win_record
-- ----------------------------

-- ----------------------------
-- Table structure for user_certification
-- ----------------------------
DROP TABLE IF EXISTS `user_certification`;
CREATE TABLE `user_certification`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '用户实名认证id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_type` int(0) NULL DEFAULT NULL COMMENT '认证类型  1普通用户 2企业用户',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '真实姓名|法人姓名',
  `identity_card_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '证件号码|法人身份证',
  `enterprise_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '企业名称',
  `enterprise_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '企业联系电话',
  `business_license` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '营业执照',
  `business_license_img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '营业执照图片',
  `status` int(0) NULL DEFAULT NULL COMMENT '0待审核 1已通过 2未通过',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审核原因',
  `identity_card_front` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '身份证正面图片',
  `identity_card_verso` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '身份证反面图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `enterprise_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '个人详细地址|企业地址',
  `is_submit` int(0) NULL DEFAULT 0 COMMENT '是否允许提交0是 1否',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '实名认证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_certification
-- ----------------------------

-- ----------------------------
-- Table structure for user_device
-- ----------------------------
DROP TABLE IF EXISTS `user_device`;
CREATE TABLE `user_device`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `device_id` bigint(0) NOT NULL COMMENT '设备ID',
  `custom_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '自定义名称',
  `is_default` tinyint(0) NOT NULL DEFAULT 0 COMMENT '是否默认 1是 0否',
  `bind_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '绑定时间',
  `unbind_time` datetime(0) NULL DEFAULT NULL COMMENT '解绑时间',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1已绑定 0已解绑',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_device_user`(`user_id`) USING BTREE,
  INDEX `idx_user_device_default`(`user_id`, `is_default`, `status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户设备绑定' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_device
-- ----------------------------

-- ----------------------------
-- Table structure for user_feedback
-- ----------------------------
DROP TABLE IF EXISTS `user_feedback`;
CREATE TABLE `user_feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '反馈类型',
  `contact` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '联系方式',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片JSON数组',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'PENDING' COMMENT '状态',
  `reply_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '回复内容',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_feedback_user`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for user_member
-- ----------------------------
DROP TABLE IF EXISTS `user_member`;
CREATE TABLE `user_member`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '成员ID',
  `user_id` bigint(0) NOT NULL COMMENT '所属用户ID',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '成员姓名',
  `avatar` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '头像',
  `gender` tinyint(0) NULL DEFAULT 0 COMMENT '性别',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `height` decimal(5, 2) NULL DEFAULT NULL COMMENT '身高',
  `weight` decimal(5, 2) NULL DEFAULT NULL COMMENT '体重',
  `relation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '关系',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_member_user`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户成员' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_member
-- ----------------------------

-- ----------------------------
-- Table structure for user_money
-- ----------------------------
DROP TABLE IF EXISTS `user_money`;
CREATE TABLE `user_money`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '钱包id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '钱包金额',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户钱包' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money
-- ----------------------------

-- ----------------------------
-- Table structure for user_money_details
-- ----------------------------
DROP TABLE IF EXISTS `user_money_details`;
CREATE TABLE `user_money_details`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '钱包详情id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `by_user_id` int(0) NULL DEFAULT NULL COMMENT '邀请用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `classify` int(0) NULL DEFAULT NULL COMMENT '用途 1购买会员 2支付订单',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型 1增加 2减少',
  `state` int(0) NULL DEFAULT 1 COMMENT '状态 1待支付 2已到账 3取消',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `user_level` int(0) NULL DEFAULT NULL COMMENT '1一级 2二级',
  `relation_id` int(0) NULL DEFAULT NULL COMMENT '关联id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1779 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money_details
-- ----------------------------

-- ----------------------------
-- Table structure for user_points_detail
-- ----------------------------
DROP TABLE IF EXISTS `user_points_detail`;
CREATE TABLE `user_points_detail`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `points` int(0) NULL DEFAULT NULL COMMENT '积分',
  `type` tinyint(1) NOT NULL COMMENT '类型 1: 增加 2: 减少',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '积分明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_points_detail
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet`;
CREATE TABLE `user_wallet`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `amount` decimal(12, 2) NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_wallet_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户钱包' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet_transaction
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet_transaction`;
CREATE TABLE `user_wallet_transaction`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `amount` decimal(12, 2) NOT NULL,
  `direction` tinyint(0) NOT NULL COMMENT '1收入 2支出',
  `transaction_type` tinyint(0) NULL DEFAULT NULL,
  `biz_type` tinyint(0) NULL DEFAULT NULL,
  `biz_id` bigint(0) NULL DEFAULT NULL,
  `status` tinyint(0) NULL DEFAULT 2 COMMENT '状态: 1=待处理, 2=已完成, 3=已取消, 4=失败',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易描述',
  `extra_data` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '扩展信息',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_wallet_tx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '钱包流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet_transaction
-- ----------------------------

-- ----------------------------
-- Table structure for verify_code
-- ----------------------------
DROP TABLE IF EXISTS `verify_code`;
CREATE TABLE `verify_code`  (
  `id` bigint(0) NOT NULL COMMENT 'id',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '手机号',
  `code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '验证码',
  `status` tinyint(1) NOT NULL COMMENT '状态 1: 未使用 2: 已使用',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of verify_code
-- ----------------------------

-- ----------------------------
-- Table structure for vip_plan
-- ----------------------------
DROP TABLE IF EXISTS `vip_plan`;
CREATE TABLE `vip_plan`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '会员名称',
  `month` int(0) NULL DEFAULT NULL COMMENT '月数',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员价格',
  `original_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '会员套餐\r\n' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_plan
-- ----------------------------
INSERT INTO `vip_plan` VALUES (2, '普通月卡', 1, 0.01, 100.00, 1, '2025-08-07 16:50:06', '2024-07-15 09:23:37');
INSERT INTO `vip_plan` VALUES (3, '普通季卡', 3, 30.00, 200.00, 2, '2025-08-07 16:50:06', '2023-07-14 11:15:27');
INSERT INTO `vip_plan` VALUES (4, '半年卡', 6, 60.00, 300.00, 3, '2025-08-07 16:50:06', '2023-07-14 11:15:41');
INSERT INTO `vip_plan` VALUES (5, '两年卡', 24, 200.00, 400.00, 4, '2025-08-07 16:50:06', '2023-07-14 11:15:55');
INSERT INTO `vip_plan` VALUES (6, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 21:23:46', NULL);
INSERT INTO `vip_plan` VALUES (7, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 21:31:25', NULL);
INSERT INTO `vip_plan` VALUES (8, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 21:33:56', NULL);
INSERT INTO `vip_plan` VALUES (9, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 21:36:04', NULL);
INSERT INTO `vip_plan` VALUES (10, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 21:44:27', NULL);
INSERT INTO `vip_plan` VALUES (11, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 22:20:33', NULL);
INSERT INTO `vip_plan` VALUES (12, 'smoke-test', NULL, NULL, NULL, NULL, '2026-07-21 22:23:31', NULL);

-- ----------------------------
-- Table structure for vip_rights
-- ----------------------------
DROP TABLE IF EXISTS `vip_rights`;
CREATE TABLE `vip_rights`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图标',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '会员特权' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_rights
-- ----------------------------
INSERT INTO `vip_rights` VALUES (1, 'https://tu.mianyazuju.com/2025/12/18/9d02408c-6c75-4192-aefe-95d475bf9416.png', 'smoke-update', 1, '2025-09-03 20:43:59', '2026-07-21 22:23:31');
INSERT INTO `vip_rights` VALUES (3, 'https://tu.mianyazuju.com/2025/12/18/91b4f6c3-5aec-42ce-b891-aa09b7ee8bf3.png', 'VIP勋章', 2, '2025-12-18 10:36:00', NULL);
INSERT INTO `vip_rights` VALUES (4, 'https://tu.mianyazuju.com/2025/12/18/ffd2e06f-b7a1-4a3b-9b74-31edc0eb7596.png', 'VIP客服', 3, '2025-12-18 10:36:19', NULL);
INSERT INTO `vip_rights` VALUES (5, 'https://tu.mianyazuju.com/2025/12/18/c5d2149a-bbbd-4ac3-9759-568a605f46ec.png', '生日礼券', 4, '2025-12-18 10:36:44', NULL);
INSERT INTO `vip_rights` VALUES (6, NULL, 'smoke-test', NULL, '2026-07-21 21:23:46', NULL);
INSERT INTO `vip_rights` VALUES (7, NULL, 'smoke-test', NULL, '2026-07-21 21:31:26', NULL);
INSERT INTO `vip_rights` VALUES (8, NULL, 'smoke-test', NULL, '2026-07-21 21:33:56', NULL);
INSERT INTO `vip_rights` VALUES (9, NULL, 'smoke-test', NULL, '2026-07-21 21:36:04', NULL);
INSERT INTO `vip_rights` VALUES (10, NULL, 'smoke-test', NULL, '2026-07-21 21:44:27', NULL);
INSERT INTO `vip_rights` VALUES (11, NULL, 'smoke-test', NULL, '2026-07-21 22:20:33', NULL);
INSERT INTO `vip_rights` VALUES (12, NULL, 'smoke-test', NULL, '2026-07-21 22:23:31', NULL);

-- ----------------------------
-- Table structure for withdraw_record
-- ----------------------------
DROP TABLE IF EXISTS `withdraw_record`;
CREATE TABLE `withdraw_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `actual_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际到账金额',
  `service_fee` decimal(10, 2) NULL DEFAULT NULL COMMENT '手续费',
  `status` int(0) NULL DEFAULT NULL COMMENT '状态 1发起提现 2提现成功 3拒绝提现',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '拒绝理由',
  `account_type` int(0) NULL DEFAULT NULL COMMENT '提现账户 1微信 2支付宝',
  `withdraw_time` datetime(0) NULL DEFAULT NULL COMMENT '转账时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdraw_record
-- ----------------------------

-- ----------------------------
-- Table structure for withdrawal_account
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_account`;
CREATE TABLE `withdrawal_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `account_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户名称',
  `account_number` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '账户账号',
  `type` tinyint(0) NOT NULL COMMENT '账户类型: 1 微信 2 支付宝',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdrawal_account
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
