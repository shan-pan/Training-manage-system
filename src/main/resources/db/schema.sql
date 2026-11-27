-- ============================================================
-- 企业内部培训管理系统 · 数据库建表脚本
-- 适用：MySQL 8.0+
-- 用法：在空数据库中执行
--   mysql -u<user> -p <database> < schema.sql
-- 说明：本文件只包含表结构（CREATE TABLE），不包含任何业务数据。
--       初始化数据请执行同目录下的 data.sql。
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE `chapter` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cou_id` bigint NOT NULL,
  `cha_index` int NOT NULL,
  `cha_title` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `cha_url` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` int NOT NULL DEFAULT '0',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

CREATE TABLE `class` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `class_stu_num` int NOT NULL DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` int NOT NULL DEFAULT '0',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

CREATE TABLE `context_subtype` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

CREATE TABLE `context_violations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `uid` bigint NOT NULL,
  `role` int NOT NULL COMMENT '1：资讯文字，2：问题文字，3：资讯评论，4：问题评论，5：课程信息，6：章节信息，7：实践活动信息，8：课程评论',
  `reference_id` bigint NOT NULL,
  `conclusion_type` int NOT NULL,
  `context_subtype_Id` int NOT NULL,
  `msg` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `keyword` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `context` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='内容违规记录表';

CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `tea_id` bigint NOT NULL COMMENT '教师ID',
  `cou_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `cou_introduction` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程介绍',
  `cou_pic` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
  `cou_type_id` bigint NOT NULL COMMENT '子类别ID',
  `cou_par_type_id` bigint NOT NULL COMMENT '父类别ID',
  `cou_price` bigint NOT NULL DEFAULT '0' COMMENT '课程价格(单位：元)',
  `cou_cata_num` int NOT NULL DEFAULT '0' COMMENT '课程章节数',
  `cou_coll_num` bigint NOT NULL DEFAULT '0' COMMENT '课程收藏数',
  `cou_like_num` bigint NOT NULL DEFAULT '0' COMMENT '课程点赞数',
  `cou_share_num` bigint NOT NULL DEFAULT '0' COMMENT '课程分享数',
  `clicks` bigint NOT NULL DEFAULT '0' COMMENT '课程点击量',
  `purchase` bigint NOT NULL DEFAULT '0' COMMENT '课程购买量',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0草稿,1上架,2下架',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程信息表';

CREATE TABLE `course_appraise` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_appraise` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程评价内容',
  `evaluate_score` int NOT NULL DEFAULT '0' COMMENT '评分(0-5分)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程评价表';

CREATE TABLE `course_class` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程-班级关联表';

CREATE TABLE `course_interaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '互动记录ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `stu_id` int NOT NULL COMMENT '学生ID',
  `collect` int NOT NULL DEFAULT '0' COMMENT '是否收藏(0:未收藏,1:已收藏)',
  `cart` int NOT NULL DEFAULT '0' COMMENT '是否加入购物车(0:未加入,1:已加入)',
  `have` int NOT NULL DEFAULT '0' COMMENT '是否购买(0:未购买,1:已购买)',
  `recommend` int NOT NULL DEFAULT '0' COMMENT '是否点赞(0:未点赞,1:已点赞)',
  `evaluate` int NOT NULL DEFAULT '0' COMMENT '是否评价(0:未评价,1:已评价)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程互动记录表';

CREATE TABLE `course_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_type_id` bigint NOT NULL COMMENT '父类型ID',
  `type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型名称',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程类型表';

CREATE TABLE `image_subtype` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '图片子类型ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '子类型名称',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='图片子类型表';

CREATE TABLE `image_violations` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '违规记录ID',
  `uid` bigint NOT NULL COMMENT '用户ID',
  `role` int NOT NULL COMMENT '图片角色(1:课程图像,2:资讯图像,3:问题图像)',
  `reference_id` bigint NOT NULL COMMENT '关联业务ID',
  `conclusion_type` int DEFAULT NULL COMMENT '判定结果(1:合规,2:不合规,3:怀疑)',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '图片URL',
  `msg` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '违规描述',
  `image_subtype_id` int NOT NULL COMMENT '图片子类型ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='图片违规记录表';

CREATE TABLE `information` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `tea_id` bigint NOT NULL COMMENT '教师ID',
  `info_title` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资讯标题',
  `info_main` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资讯正文内容',
  `info_like` bigint NOT NULL DEFAULT '0' COMMENT '点赞数',
  `info_collection` bigint NOT NULL DEFAULT '0' COMMENT '收藏数',
  `info_comment` bigint NOT NULL DEFAULT '0' COMMENT '评论数',
  `info_image` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资讯封面图URL',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='资讯信息表';

CREATE TABLE `information_collection` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `info_id` bigint NOT NULL COMMENT '资讯ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_info` (`stu_id`,`info_id`) USING BTREE COMMENT '防止重复收藏'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='资讯收藏记录表';

CREATE TABLE `information_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `info_id` bigint NOT NULL COMMENT '资讯ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `content` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `info_like_num` bigint NOT NULL DEFAULT '0' COMMENT '点赞数',
  `at_id` bigint NOT NULL DEFAULT '0' COMMENT '被@用户ID(0表示未@)',
  `parent_comments_id` bigint NOT NULL DEFAULT '0' COMMENT '父评论ID(0表示一级评论)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='资讯评论表';

CREATE TABLE `information_comments_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `info_com_id` bigint NOT NULL COMMENT '资讯评论ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_comment` (`stu_id`,`info_com_id`) USING BTREE COMMENT '防止重复点赞'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='资讯评论点赞记录表';

CREATE TABLE `information_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `info_id` bigint NOT NULL COMMENT '资讯ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_info` (`stu_id`,`info_id`) USING BTREE COMMENT '防止重复点赞'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='资讯点赞记录表';

CREATE TABLE `learning_progress` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '进度记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `recording` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '学习记录描述',
  `time` bigint NOT NULL DEFAULT '0' COMMENT '学习时长(单位：秒)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '学生课程学习记录唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生学习进度记录表';

CREATE TABLE `message_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `role` int NOT NULL COMMENT '评论类型(1:问题评论,2:资讯评论的评论,3:问题评论的评论,4:资讯评论)',
  `relevancy_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `stu_id` bigint DEFAULT NULL COMMENT '学生ID',
  `tea_id` bigint DEFAULT NULL COMMENT '教师ID',
  `content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `issuer_id` bigint DEFAULT NULL COMMENT '发布者ID(学生)',
  `issuer_tea_id` bigint DEFAULT NULL COMMENT '发布者ID(教师)',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态(0:正常)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='消息评论表';

CREATE TABLE `message_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `role` int NOT NULL COMMENT '点赞类型(1:问题点赞,2:资讯评论点赞,3:问题评论点赞)',
  `relevancy_id` bigint DEFAULT NULL COMMENT '关联业务ID(问题ID/评论ID)',
  `stu_id` bigint NOT NULL COMMENT '点赞学生ID',
  `content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '点赞内容描述',
  `issuer_id` bigint NOT NULL COMMENT '被点赞对象发布者ID',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态(0:正常)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_role_stu_relevancy` (`role`,`stu_id`,`relevancy_id`) USING BTREE COMMENT '防止重复点赞'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='消息点赞记录表';

CREATE TABLE `message_system` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `role` int DEFAULT NULL COMMENT '消息类型(1:系统通知,2:订单通知,3:采纳通知,4-11:各类违规通知)',
  `relevancy_id` bigint NOT NULL COMMENT '关联业务ID',
  `stu_id` bigint DEFAULT NULL COMMENT '接收学生ID',
  `tea_id` bigint DEFAULT NULL COMMENT '接收教师ID',
  `content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态(0:未读,1:已读)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_msg_stu_status` (`stu_id`,`status`,`create_time`) USING BTREE COMMENT '学生消息索引',
  KEY `idx_msg_tea_status` (`tea_id`,`status`,`create_time`) USING BTREE COMMENT '教师消息索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统消息通知表';

CREATE TABLE `practice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '实践活动ID',
  `tea_id` bigint NOT NULL COMMENT '教师ID',
  `cou_id` bigint NOT NULL COMMENT '关联课程ID',
  `pra_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '实践活动名称',
  `pra_site` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '实践地点',
  `pra_main` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '实践内容描述',
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '结束时间',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态(0:未开始,1:进行中,2:已结束)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='课程实践活动表';

CREATE TABLE `student` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `user_id` bigint NOT NULL COMMENT '用户ID(逻辑外键)',
  `stu_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '学生姓名(默认用户名)',
  `stu_study_time` bigint NOT NULL DEFAULT '0' COMMENT '总学习时长(单位:分钟)',
  `study_seconds` bigint NOT NULL DEFAULT '0' COMMENT '累计学习秒数',
  `stu_score` bigint DEFAULT '100' COMMENT '学生积分',
  `department` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '部门',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '邮箱',
  `clock` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0000000' COMMENT '打卡记录(7位字符串)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生信息表';

CREATE TABLE `student_class` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_class` (`stu_id`,`class_id`) USING BTREE COMMENT '学生班级唯一关联约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生班级关联表';

CREATE TABLE `student_clock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '打卡记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `check_date` date NOT NULL COMMENT '打卡日期(按天)',
  `time` int NOT NULL COMMENT '打卡时间(时间戳)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_date` (`stu_id`,`check_date`) USING BTREE COMMENT '学生每日签到唯一约束',
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_time` (`time`) USING BTREE COMMENT '打卡时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生打卡记录表';

CREATE TABLE `student_course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `cou_type` int NOT NULL DEFAULT '0' COMMENT '课程类型(0:自选课,1:班级课)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '学生课程唯一关联约束',
  KEY `idx_cou_type` (`cou_type`) USING BTREE COMMENT '课程类型索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程关联表';

CREATE TABLE `student_course_appraise` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `cou_appraise` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '课程评价内容',
  `evaluate_score` int DEFAULT NULL COMMENT '评分(0-5分)',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '防止重复评价'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程评价表';

CREATE TABLE `student_course_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '防止重复加入购物车'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程购物车表';

CREATE TABLE `student_course_collection` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '防止重复收藏'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程收藏关联表';

CREATE TABLE `student_course_fancy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '防止重复点赞'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程点赞表';

CREATE TABLE `student_course_progress` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '进度记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `cha_id` bigint NOT NULL COMMENT '章节ID',
  `learned_duration` bigint NOT NULL DEFAULT '0' COMMENT '已学习时长(单位:秒)',
  `media_progress` bigint DEFAULT '0' COMMENT '媒体进度(单位:秒)',
  `media_duration` bigint NOT NULL COMMENT '媒体总时长(单位:秒)',
  `learned_status` int NOT NULL DEFAULT '0' COMMENT '学习状态(0:学习中,1:已完成)',
  `score_awarded` tinyint NOT NULL DEFAULT '0' COMMENT '是否已发放完成积分',
  `positioning` bigint DEFAULT NULL COMMENT '上一次播放位置(单位:秒)',
  `point` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '学习进度标记点',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_cou_cha` (`stu_id`,`cou_id`,`cha_id`) USING BTREE COMMENT '学生课程章节唯一进度记录',
  KEY `idx_stu_cou` (`stu_id`,`cou_id`) USING BTREE COMMENT '学生课程索引',
  KEY `idx_cha_id` (`cha_id`) USING BTREE COMMENT '章节索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生课程学习进度表(自选课程)';

CREATE TABLE `student_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单流水号',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `amount` bigint DEFAULT NULL COMMENT '订单金额(单位见 amount_unit)',
  `amount_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'points' COMMENT '金额单位:points(积分)/cent(分)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0待支付,1已支付,2已取消,3已退款',
  `pay_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '支付方式',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_code` (`code`) USING BTREE COMMENT '订单流水号唯一约束',
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_stu_status` (`stu_id`,`status`) USING BTREE COMMENT '学生订单状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生订单表';

CREATE TABLE `student_order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL COMMENT '关联订单ID',
  `cou_id` bigint NOT NULL COMMENT '课程ID',
  `cou_price` bigint NOT NULL COMMENT '课程价格(单位：元)',
  `cou_pic` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '课程封面URL',
  `tea_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教师姓名',
  `cou_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_order_id` (`order_id`) USING BTREE COMMENT '订单ID索引',
  KEY `idx_cou_id` (`cou_id`) USING BTREE COMMENT '课程ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生订单明细表';

CREATE TABLE `student_practice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `pra_id` bigint NOT NULL COMMENT '实践活动ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_pra` (`stu_id`,`pra_id`) USING BTREE COMMENT '防止重复关联'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生实践活动关联表';

CREATE TABLE `student_score_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分明细ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `way` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '积分获取/消耗途径',
  `detail` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '积分变动详情',
  `points` bigint NOT NULL DEFAULT '0' COMMENT '本次积分变动值(正加负减)',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引',
  KEY `idx_score_stu_time` (`stu_id`,`create_time`) USING BTREE COMMENT '学生积分时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生积分变动明细表';

CREATE TABLE `teacher` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '教师ID',
  `user_id` bigint NOT NULL COMMENT '用户ID(逻辑外键)',
  `tea_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教师姓名(默认用户名)',
  `cours_num` int NOT NULL DEFAULT '0' COMMENT '课程数量',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_user_id` (`user_id`) USING BTREE COMMENT '确保用户唯一性'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='教师信息表';

CREATE TABLE `teacher_class` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联记录ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `tea_id` bigint NOT NULL COMMENT '教师ID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_tea_class` (`tea_id`,`class_id`) USING BTREE COMMENT '防止教师重复关联班级'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='教师班级关联表';

CREATE TABLE `today_situation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `time` bigint NOT NULL COMMENT '时间戳(记录日期)',
  `score` bigint NOT NULL DEFAULT '0' COMMENT '当日积分',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_time` (`stu_id`,`time`) USING BTREE COMMENT '学生每日记录唯一约束',
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_time` (`time`) USING BTREE COMMENT '时间戳索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='学生每日情况记录表';

CREATE TABLE `topic_question` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `stu_id` bigint DEFAULT NULL COMMENT '提问学生ID(逻辑外键)',
  `tea_id` bigint DEFAULT NULL COMMENT '回答教师ID(逻辑外键)',
  `has_adopt` int NOT NULL DEFAULT '0' COMMENT '采纳状态(0:未采纳,>0:采纳的回答ID)',
  `content` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '问题内容',
  `like_num` int DEFAULT '0' COMMENT '点赞数',
  `question_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '问题类型',
  `collection_num` int DEFAULT '0' COMMENT '收藏数',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `class_id` bigint DEFAULT NULL COMMENT '关联班级ID(逻辑外键)',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_tea_id` (`tea_id`) USING BTREE COMMENT '教师ID索引',
  KEY `idx_class_id` (`class_id`) USING BTREE COMMENT '班级ID索引',
  KEY `idx_has_adopt` (`has_adopt`) USING BTREE COMMENT '采纳状态索引',
  FULLTEXT KEY `ft_content` (`content`) COMMENT '内容全文索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='话题/问题表';

CREATE TABLE `topic_question_collection` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `q_id` bigint NOT NULL COMMENT '问题ID',
  `collection` int NOT NULL COMMENT '收藏状态(1:收藏,0:取消)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_question` (`stu_id`,`q_id`) USING BTREE COMMENT '防止重复收藏',
  KEY `idx_q_id` (`q_id`) USING BTREE COMMENT '问题ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='问题收藏记录表';

CREATE TABLE `topic_question_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `q_id` bigint NOT NULL COMMENT '关联问题ID',
  `stu_id` bigint DEFAULT NULL COMMENT '评论学生ID',
  `tea_id` bigint DEFAULT NULL COMMENT '评论教师ID',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `has_adopt` int DEFAULT '0' COMMENT '采纳状态(0:未采纳,1:已采纳)',
  `like_num` int DEFAULT '0' COMMENT '点赞数',
  `at_id` bigint NOT NULL DEFAULT '0' COMMENT '被@用户ID(0表示未@)',
  `parent_comments_id` bigint NOT NULL DEFAULT '0' COMMENT '父评论ID(0表示一级评论)',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id` DESC) USING BTREE,
  KEY `idx_q_id` (`q_id`) USING BTREE COMMENT '问题ID索引',
  KEY `idx_stu_id` (`stu_id`) USING BTREE COMMENT '学生ID索引',
  KEY `idx_tea_id` (`tea_id`) USING BTREE COMMENT '教师ID索引',
  KEY `idx_at_id` (`at_id`) USING BTREE COMMENT '被@用户ID索引',
  KEY `idx_parent_comments_id` (`parent_comments_id`) USING BTREE COMMENT '父评论ID索引',
  FULLTEXT KEY `ft_content` (`content`) COMMENT '内容全文索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='问题评论表';

CREATE TABLE `topic_question_comment_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `c_id` bigint NOT NULL COMMENT '评论ID',
  `like` int NOT NULL COMMENT '点赞状态(1:点赞,0:取消)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_comment` (`stu_id`,`c_id`) USING BTREE COMMENT '防止重复点赞',
  KEY `idx_c_id` (`c_id`) USING BTREE COMMENT '评论ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='问题评论点赞表';

CREATE TABLE `topic_question_img` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `q_id` bigint DEFAULT NULL COMMENT '关联问题ID',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '图片URL地址',
  `deleted` int DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_q_id` (`q_id`) USING BTREE COMMENT '问题ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='问题图片表';

CREATE TABLE `topic_question_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
  `stu_id` bigint NOT NULL COMMENT '学生ID',
  `q_id` bigint DEFAULT NULL COMMENT '关联问题ID',
  `like` int DEFAULT NULL COMMENT '点赞状态(1:点赞,0:取消)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stu_question` (`stu_id`,`q_id`) USING BTREE COMMENT '防止重复点赞',
  KEY `idx_q_id` (`q_id`) USING BTREE COMMENT '问题ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='问题点赞记录表';

CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `role` int NOT NULL COMMENT '用户角色(0:教师,1:学生)',
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `pic` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '头像URL',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_username` (`username`) USING BTREE COMMENT '用户名唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='用户基础信息表';

CREATE TABLE `user_violations` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `uid` bigint NOT NULL COMMENT '用户ID',
  `violations` int NOT NULL DEFAULT '0' COMMENT '违规次数',
  `mushin` int NOT NULL DEFAULT '0' COMMENT '禁言状态(0:正常,1:禁言)',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_uid` (`uid`) USING BTREE COMMENT '用户ID索引',
  KEY `idx_mushin` (`mushin`) USING BTREE COMMENT '禁言状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='用户违规记录表';

CREATE TABLE `sys_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `uploader_user_id` bigint NOT NULL COMMENT '上传用户ID(user.id)',
  `file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件类型:image/video/avatar',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '原始文件名',
  `stored_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '存储文件名(UUID)',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '访问URL',
  `mime_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'MIME类型',
  `size` bigint NOT NULL DEFAULT '0' COMMENT '文件大小(字节)',
  `sha256` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'SHA-256',
  `ref_count` int NOT NULL DEFAULT '0' COMMENT '业务引用数',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '1正常,0待清理',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT '0' COMMENT '删除标记(0:未删除,1:已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stored_name` (`stored_name`) USING BTREE,
  UNIQUE KEY `uk_url` (`url`) USING BTREE,
  KEY `idx_uploader_user_id` (`uploader_user_id`) USING BTREE,
  KEY `idx_sha256` (`sha256`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='文件元数据表';
