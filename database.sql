-- 跳绳运动馆管理系统 数据库设计
-- Database: ydstadium

-- 1. 会员表
CREATE TABLE `member` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `gender` TINYINT DEFAULT 0 COMMENT '性别(0未知,1男,2女)',
    `birthday` DATE COMMENT '出生日期',
    `avatar` VARCHAR(255) COMMENT '头像',
    `total_hours` INT DEFAULT 0 COMMENT '总课时',
    `used_hours` INT DEFAULT 0 COMMENT '已消课时',
    `password` VARCHAR(255) COMMENT '登录密码',
    `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色(admin/coach/user)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 2. 教练表
CREATE TABLE `coach` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `gender` TINYINT DEFAULT 0 COMMENT '性别(0未知,1男,2女)',
    `avatar` VARCHAR(255) COMMENT '头像',
    `specialty` VARCHAR(100) COMMENT '擅长项目',
    `level` TINYINT DEFAULT 1 COMMENT '教练等级(1初级,2中级,3高级)',
    `salary` DECIMAL(10,2) DEFAULT 0.00 COMMENT '薪资',
    `awards` VARCHAR(255) COMMENT '获奖情况',
    `user_id` BIGINT COMMENT '关联会员账号ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0离职,1在职)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 3. 课程表
CREATE TABLE `course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `coach_id` BIGINT NOT NULL COMMENT '教练ID',
    `course_type` TINYINT DEFAULT 1 COMMENT '课程类型(1基础,2进阶,3竞技)',
    `max_students` INT DEFAULT 10 COMMENT '最大人数',
    `duration` INT DEFAULT 60 COMMENT '时长(分钟)',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `description` TEXT COMMENT '课程描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用,1正常)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY `idx_coach_id` (`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 4. 预约表
CREATE TABLE `booking` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `venue_id` BIGINT COMMENT '场地ID',
    `booking_date` DATE NOT NULL COMMENT '预约日期',
    `time_slot` VARCHAR(20) NOT NULL COMMENT '时间段',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0待确认,1已确认,2已完成,3已取消)',
    `remark` VARCHAR(255) COMMENT '备注',
    `total_hours` INT DEFAULT 0 COMMENT '总课时',
    `used_hours` INT DEFAULT 0 COMMENT '已消课时',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY `idx_member_id` (`member_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_booking_date` (`booking_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 5. 收费记录表
CREATE TABLE `payment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
    `payment_type` TINYINT NOT NULL COMMENT '类型(1充值,2消费,3退款)',
    `pay_method` TINYINT DEFAULT 1 COMMENT '支付方式(1微信,2支付宝,3现金,4刷卡)',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `remark` VARCHAR(255) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收费记录表';

-- 6. 考勤表
CREATE TABLE `attendance` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `booking_id` BIGINT NOT NULL COMMENT '预约ID',
    `check_in_time` DATETIME COMMENT '签到时间',
    `check_out_time` DATETIME COMMENT '签退时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY `idx_member_id` (`member_id`),
    KEY `idx_booking_id` (`booking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤表';

-- 7. 场地表
CREATE TABLE `venue` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(50) NOT NULL COMMENT '场地名称',
    `capacity` INT DEFAULT 0 COMMENT '容纳人数',
    `area` DECIMAL(10,2) DEFAULT 0.00 COMMENT '面积(平方米)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用,1正常)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地表';

-- 8. 比赛活动表
CREATE TABLE `competition` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `venue_id` BIGINT COMMENT '场地ID',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `max_participants` INT DEFAULT 0 COMMENT '最大参与人数',
    `description` TEXT COMMENT '活动描述',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0未开始,1进行中,2已结束)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY `idx_venue_id` (`venue_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛活动表';

-- 9. 成绩记录表
CREATE TABLE `score_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `competition_id` BIGINT COMMENT '比赛ID(可为空,日常训练)',
    `score_type` VARCHAR(50) COMMENT '成绩类型(30秒单摇,1分钟双摇等)',
    `score_value` INT COMMENT '成绩值(跳绳次数)',
    `record_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    KEY `idx_member_id` (`member_id`),
    KEY `idx_competition_id` (`competition_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩记录表';

-- 10. 设备器材表
CREATE TABLE `equipment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(50) NOT NULL COMMENT '器材名称',
    `type` TINYINT DEFAULT 1 COMMENT '类型(1跳绳,2计数器,3其他)',
    `quantity` INT DEFAULT 0 COMMENT '数量',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0报废,1正常,2维修中)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备器材表';

-- 11. 公告通知表
CREATE TABLE `notice` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `notice_type` TINYINT DEFAULT 1 COMMENT '类型(1公告,2活动,3通知)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0下架,1发布)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告通知表';

-- 12. 会员课程关联表
CREATE TABLE `member_course` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `total_hours` INT DEFAULT 0 COMMENT '总课时',
    `used_hours` INT DEFAULT 0 COMMENT '已消课时',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用,1正常)',
    `enroll_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报课时间',
    `expire_time` DATETIME COMMENT '有效期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY `idx_member_id` (`member_id`),
    KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员课程关联表';

-- 13. 课程排课表
CREATE TABLE `course_schedule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `day_of_week` INT NOT NULL COMMENT '星期(1-7,1周一)',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `venue_id` BIGINT COMMENT '场地ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用,1正常)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程排课表';

-- 14. 比赛报名表
CREATE TABLE `competition_registration` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `competition_id` BIGINT NOT NULL COMMENT '比赛ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0取消,1已报名,2已参赛,3获奖)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    KEY `idx_competition_id` (`competition_id`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛报名表';

-- 15. 套餐产品表
CREATE TABLE `product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '产品名称',
    `type` VARCHAR(20) NOT NULL COMMENT '类型(card/package/private)',
    `total_hours` INT DEFAULT 0 COMMENT '总课时',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `validity_days` INT DEFAULT 365 COMMENT '有效期(天)',
    `description` VARCHAR(255) COMMENT '描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用,1正常)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐产品表';

INSERT INTO product (name, type, total_hours, price, validity_days, description) VALUES
('10次次卡', 'card', 10, 800.00, 180, '适合体验型学员'),
('20次次卡', 'card', 20, 1400.00, 365, '适合常规训练'),
('季卡(不限次)', 'card', 99, 2800.00, 90, '三个月内不限次数'),
('年卡(不限次)', 'card', 365, 6800.00, 365, '一年内不限次数'),
('竞技训练包', 'package', 30, 2500.00, 180, '竞技方向专项训练'),
('一对一私教10节', 'private', 10, 2800.00, 90, '一对一专业指导');

INSERT INTO member (name, phone, password, role) VALUES ('管理员', '13800138000', '123456', 'admin'); 
