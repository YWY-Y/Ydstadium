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
    `member_type` TINYINT DEFAULT 1 COMMENT '会员类型(1普通,2VIP,3年卡)',
    `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0禁用,1正常)',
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
    `booking_date` DATE NOT NULL COMMENT '预约日期',
    `time_slot` VARCHAR(20) NOT NULL COMMENT '时间段',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0待确认,1已确认,2已完成,3已取消)',
    `remark` VARCHAR(255) COMMENT '备注',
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
INSERT INTO member (name, phone, status) VALUES ('管理员', '13800138000', 1); 
