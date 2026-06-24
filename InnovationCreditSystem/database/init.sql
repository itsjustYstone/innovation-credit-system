-- 创新学分认证系统数据库
-- 创建数据库
CREATE DATABASE IF NOT EXISTS innovation_credit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE innovation_credit;

-- 用户表（学生、教师、管理员共用）
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/学号/工号',
    `password` VARCHAR(128) NOT NULL DEFAULT '123456' COMMENT '密码（默认123456）',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `role` ENUM('STUDENT', 'TEACHER', 'ADMIN') NOT NULL COMMENT '角色：学生、教师、管理员',
    `gender` VARCHAR(10) COMMENT '性别',
    `phone` VARCHAR(20) COMMENT '电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`),
    INDEX `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学生扩展信息表
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT NOT NULL UNIQUE,
    `student_number` VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    `grade` VARCHAR(20) COMMENT '年级',
    `major` VARCHAR(100) COMMENT '专业',
    `college` VARCHAR(100) COMMENT '学院',
    `class_name` VARCHAR(50) COMMENT '班级',
    `advisor_id` INT COMMENT '导师ID（关联user表）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`advisor_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
    INDEX `idx_student_number` (`student_number`),
    INDEX `idx_advisor` (`advisor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- 教师扩展信息表
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT NOT NULL UNIQUE,
    `teacher_number` VARCHAR(20) NOT NULL UNIQUE COMMENT '工号',
    `title` VARCHAR(50) COMMENT '职称',
    `college` VARCHAR(100) COMMENT '学院',
    `research_area` VARCHAR(200) COMMENT '研究方向',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX `idx_teacher_number` (`teacher_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息表';

-- 管理员扩展信息表
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT NOT NULL UNIQUE,
    `admin_number` VARCHAR(20) NOT NULL UNIQUE COMMENT '管理员编号',
    `department` VARCHAR(100) COMMENT '部门',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员信息表';

-- 学分认证标准表
DROP TABLE IF EXISTS `credit_standard`;
CREATE TABLE `credit_standard` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `category` VARCHAR(50) NOT NULL COMMENT '类别：竞赛、技能训练、创业活动等',
    `item_name` VARCHAR(200) NOT NULL COMMENT '项目名称',
    `level` VARCHAR(50) COMMENT '等级/层次',
    `score` DECIMAL(4,1) NOT NULL COMMENT '学分分值',
    `description` TEXT COMMENT '评分细则说明',
    `max_times` INT DEFAULT 1 COMMENT '最高申请次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学分认证标准表';

-- 学分申请主表
DROP TABLE IF EXISTS `credit_application`;
CREATE TABLE `credit_application` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `application_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    `student_id` INT NOT NULL COMMENT '学生ID',
    `teacher_id` INT NOT NULL COMMENT '审核教师ID',
    `total_apply_score` DECIMAL(5,1) DEFAULT 0 COMMENT '总申请学分',
    `total_approved_score` DECIMAL(5,1) DEFAULT 0 COMMENT '总认定学分',
    `grade` VARCHAR(20) COMMENT '评定等级',
    `status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING' COMMENT '状态：待审核、已通过、已驳回',
    `apply_date` DATE NOT NULL COMMENT '申请日期',
    `approve_date` DATE COMMENT '审核日期',
    `approve意见` TEXT COMMENT '审核意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`student_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`teacher_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX `idx_application_number` (`application_number`),
    INDEX `idx_student` (`student_id`),
    INDEX `idx_teacher` (`teacher_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学分申请主表';

-- 学分申请明细表
DROP TABLE IF EXISTS `credit_item`;
CREATE TABLE `credit_item` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `application_id` INT NOT NULL,
    `category` VARCHAR(50) NOT NULL COMMENT '学分类别',
    `item_name` VARCHAR(200) NOT NULL COMMENT '项目名称',
    `content` TEXT COMMENT '申请内容/描述',
    `apply_score` DECIMAL(4,1) NOT NULL COMMENT '申请学分',
    `approved_score` DECIMAL(4,1) DEFAULT 0 COMMENT '认定学分',
    `material_path` VARCHAR(500) COMMENT '证明材料路径',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`application_id`) REFERENCES `credit_application`(`id`) ON DELETE CASCADE,
    INDEX `idx_application` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学分申请明细表';

-- 系统日志表
DROP TABLE IF EXISTS `system_log`;
CREATE TABLE `system_log` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `action` VARCHAR(100) NOT NULL COMMENT '操作类型',
    `detail` TEXT COMMENT '操作详情',
    `ip_address` VARCHAR(50),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- 插入默认管理员（用户名：admin，密码：admin123）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('admin', 'admin123', '系统管理员', 'ADMIN', 1);

INSERT INTO `admin` (`user_id`, `admin_number`, `department`)
SELECT id, 'A001', '教务处' FROM `user` WHERE username = 'admin';

-- 插入学分认证标准（示例数据）
INSERT INTO `credit_standard` (`category`, `item_name`, `level`, `score`, `description`, `max_times`) VALUES
-- 学科竞赛类
('学科竞赛', '国际级学科竞赛一等奖', '一等奖', 6.0, '在国际级学科竞赛中获得一等奖', 1),
('学科竞赛', '国际级学科竞赛二等奖', '二等奖', 5.0, '在国际级学科竞赛中获得二等奖', 1),
('学科竞赛', '国际级学科竞赛三等奖', '三等奖', 4.0, '在国际级学科竞赛中获得三等奖', 1),
('学科竞赛', '国家级学科竞赛一等奖', '一等奖', 5.0, '在国家级学科竞赛中获得一等奖', 1),
('学科竞赛', '国家级学科竞赛二等奖', '二等奖', 4.0, '在国家级学科竞赛中获得二等奖', 1),
('学科竞赛', '国家级学科竞赛三等奖', '三等奖', 3.0, '在国家级学科竞赛中获得三等奖', 1),
('学科竞赛', '省级学科竞赛一等奖', '一等奖', 3.0, '在省级学科竞赛中获得一等奖', 1),
('学科竞赛', '省级学科竞赛二等奖', '二等奖', 2.0, '在省级学科竞赛中获得二等奖', 1),
('学科竞赛', '省级学科竞赛三等奖', '三等奖', 1.5, '在省级学科竞赛中获得三等奖', 1),

-- 技能训练类
('技能训练', 'CCF软件能力认证CSP 250分及以上', '250分以上', 4.0, 'CCF CSP认证成绩达到250分及以上', 1),
('技能训练', 'CCF软件能力认证CSP 200-249分', '200-249分', 3.0, 'CCF CSP认证成绩达到200-249分', 1),
('技能训练', 'CCF软件能力认证CSP 150-199分', '150-199分', 2.0, 'CCF CSP认证成绩达到150-199分', 1),
('技能训练', 'CCF软件能力认证CSP 100-149分', '100-149分', 1.0, 'CCF CSP认证成绩达到100-149分', 1),
('技能训练', '职业资格证书高级', '高级', 2.0, '国家职业资格目录内专业技术人员职业资格高级证书', 2),
('技能训练', '职业资格证书中级', '中级', 2.0, '国家职业资格目录内专业技术人员职业资格中级证书', 2),
('技能训练', '职业资格证书初级', '初级', 1.0, '国家职业资格目录内专业技术人员职业资格初级证书', 2),
('技能训练', '专业相关培训32学时以上', '培训', 1.0, '国家行政部门或知名IT企业组织的与本专业相关的课外培训，学时超过32学时', 3),

-- 创业活动类
('创业活动', '参加创业沙龙、讲座4次以上', '讲座', 1.0, '参加学校或学院组织的创业沙龙、讲座4次以上', 1),
('创业活动', '参加国际或全国性学术会议', '学术会议', 0.5, '每参加1次本专业领域内的国际或全国性学术会议', 5);

SELECT '数据库创建完成！' AS message;
