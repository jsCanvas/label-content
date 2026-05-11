-- 创作者平台数据库初始化脚本
-- Creator Platform Database Initialization

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS creator_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE creator_platform;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar TEXT COMMENT '头像URL(支持SVG data URI)',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    role TINYINT DEFAULT 0 COMMENT '角色: 0-普通用户 1-创作者 2-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创作者表
CREATE TABLE creators (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    real_name VARCHAR(50) COMMENT '真实姓名',
    id_card VARCHAR(20) COMMENT '身份证号',
    introduction TEXT COMMENT '个人简介',
    category VARCHAR(50) COMMENT '创作领域',
    fans_count INT DEFAULT 0 COMMENT '粉丝数',
    works_count INT DEFAULT 0 COMMENT '作品数',
    total_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '总收入',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-已通过 2-已拒绝',
    apply_reason TEXT COMMENT '申请理由',
    reject_reason VARCHAR(255) COMMENT '拒绝原因',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='创作者表';

-- 作品表
CREATE TABLE works (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    creator_id BIGINT NOT NULL COMMENT '创作者ID',
    title VARCHAR(200) NOT NULL COMMENT '作品标题',
    content TEXT COMMENT '作品内容',
    cover_url TEXT COMMENT '封面图URL(支持SVG data URI)',
    media_url VARCHAR(255) COMMENT '媒体文件URL',
    media_type TINYINT DEFAULT 0 COMMENT '类型: 0-图文 1-视频',
    is_paid TINYINT DEFAULT 0 COMMENT '是否付费: 0-免费 1-付费',
    price DECIMAL(8,2) DEFAULT 0.00 COMMENT '价格',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-草稿 1-已发布 2-已下架',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_creator_id (creator_id),
    INDEX idx_status (status),
    INDEX idx_is_paid (is_paid),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- 关注表
CREATE TABLE follows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    creator_id BIGINT NOT NULL COMMENT '创作者ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_creator (user_id, creator_id),
    INDEX idx_user_id (user_id),
    INDEX idx_creator_id (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注表';

-- 打赏记录表
CREATE TABLE tips (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '打赏用户ID',
    creator_id BIGINT NOT NULL COMMENT '被打赏创作者ID',
    work_id BIGINT COMMENT '作品ID(可空)',
    amount DECIMAL(10,2) NOT NULL COMMENT '打赏金额',
    message VARCHAR(255) COMMENT '打赏留言',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_work_id (work_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打赏记录表';

-- 评论表
CREATE TABLE comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_id BIGINT NOT NULL COMMENT '作品ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID',
    content TEXT NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已删除 1-正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_work_id (work_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 购买记录表
CREATE TABLE purchases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    amount DECIMAL(8,2) NOT NULL COMMENT '支付金额',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_work (user_id, work_id),
    INDEX idx_user_id (user_id),
    INDEX idx_work_id (work_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买记录表';

-- 点赞记录表
CREATE TABLE likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    target_id BIGINT NOT NULL COMMENT '目标ID',
    target_type TINYINT NOT NULL COMMENT '类型: 1-作品 2-评论',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_target (user_id, target_id, target_type),
    INDEX idx_target (target_id, target_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- ======================= 初始化演示数据 =======================

-- 插入用户数据 (使用SVG占位图标)
INSERT INTO users (username, password, nickname, avatar, email, role, balance, status) VALUES
('admin', '123456', '管理员', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23667eea" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E管%3C/text%3E%3C/svg%3E', 'admin@creator.com', 2, 0.00, 1),
('creator1', '123456', '小明创作', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%234CAF50" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E明%3C/text%3E%3C/svg%3E', 'creator1@creator.com', 1, 1580.50, 1),
('creator2', '123456', '艺术家阿华', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23FF9800" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E华%3C/text%3E%3C/svg%3E', 'creator2@creator.com', 1, 3250.00, 1),
('creator3', '123456', '摄影师老李', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%232196F3" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E李%3C/text%3E%3C/svg%3E', 'creator3@creator.com', 1, 890.00, 1),
('user1', '123456', '忠实粉丝', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%239C27B0" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E粉%3C/text%3E%3C/svg%3E', 'user1@creator.com', 0, 500.00, 1),
('user2', '123456', '路人甲', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23607D8B" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E甲%3C/text%3E%3C/svg%3E', 'user2@creator.com', 0, 200.00, 1),
('user3', '123456', '小红', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23E91E63" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E红%3C/text%3E%3C/svg%3E', 'user3@creator.com', 0, 350.00, 1),
('user4', '123456', '阳光少年', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23FFC107" width="100" height="100"/%3E%3Ctext x="50" y="65" text-anchor="middle" fill="white" font-size="40" font-family="Arial"%3E阳%3C/text%3E%3C/svg%3E', 'user4@creator.com', 0, 100.00, 1);

-- 插入创作者数据
INSERT INTO creators (user_id, real_name, introduction, category, fans_count, works_count, total_income, status) VALUES
(2, '张明', '资深自媒体人，专注于科技数码领域的内容创作，已持续创作5年。', '科技数码', 15680, 48, 28500.00, 1),
(3, '王华', '独立艺术家，擅长油画和数字绑画，作品多次参加国内外艺术展览。', '艺术绘画', 8920, 35, 45200.00, 1),
(4, '李强', '职业摄影师，10年风光摄影经验，足迹遍布全球30多个国家。', '摄影', 6540, 62, 18900.00, 1);

-- 插入作品数据 (使用SVG占位图标)
INSERT INTO works (creator_id, title, content, cover_url, media_type, is_paid, price, view_count, like_count, comment_count, status) VALUES
(1, '2024年最值得购买的10款数码产品', '在这个科技飞速发展的时代，数码产品更新迭代非常快。本文为大家精选了2024年最值得入手的10款数码产品，涵盖手机、平板、耳机等多个品类...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%233498db" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E科技数码%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E数码产品推荐%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 15680, 892, 156, 1),
(1, '【付费】深度评测：旗舰手机性能对比', '本期为大家带来五款旗舰手机的深度性能对比测试，包含CPU性能、GPU性能、续航测试、发热测试等多个维度的详细数据...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%232980b9" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E手机评测%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffd700" font-size="16" font-family="Arial"%3E付费内容%3C/text%3E%3C/svg%3E', 0, 1, 9.90, 3280, 445, 89, 1),
(1, '新手入门：如何选购第一台相机', '很多朋友问我新手应该如何选购相机，今天就来详细聊聊这个话题。首先要明确自己的预算和需求...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%231abc9c" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E相机选购%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E新手入门指南%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 8920, 567, 234, 1),
(2, '油画技法：光影的艺术表达', '光影是油画中最重要的元素之一，掌握好光影的表达可以让作品更具立体感和氛围感。今天分享几个实用的光影处理技巧...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%239b59b6" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E油画技法%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E光影艺术表达%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 6540, 723, 98, 1),
(2, '【付费】数字绘画从入门到精通', '这是一套完整的数字绘画教程，从软件基础到高级技巧，手把手带你成为数字绘画高手。适合零基础学员...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%238e44ad" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E数字绘画%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffd700" font-size="16" font-family="Arial"%3E付费教程%3C/text%3E%3C/svg%3E', 0, 1, 29.90, 4520, 612, 145, 1),
(2, '我的艺术创作之路', '从小热爱绘画，大学主修美术专业，毕业后成为独立艺术家。这一路走来有欢笑也有泪水，今天想和大家分享我的故事...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%23e74c3c" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E创作之路%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E艺术家的故事%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 12300, 1890, 456, 1),
(3, '风光摄影：如何拍出震撼的日出', '日出是风光摄影中最经典的题材之一。想要拍出震撼的日出照片，需要做好充分的准备工作...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%23f39c12" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E风光摄影%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E震撼日出%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 9870, 834, 167, 1),
(3, '【付费】后期修图完整工作流', '分享我多年积累的后期修图工作流程，包含RAW处理、色彩调整、局部处理等完整步骤...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%23d35400" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E后期修图%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffd700" font-size="16" font-family="Arial"%3E付费工作流%3C/text%3E%3C/svg%3E', 0, 1, 19.90, 2340, 298, 56, 1),
(3, '旅行摄影：记录路上的精彩瞬间', '旅行摄影不同于风光摄影，更注重捕捉人文和瞬间。今天分享一些旅行摄影的心得体会...', 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 225"%3E%3Crect fill="%2327ae60" width="400" height="225"/%3E%3Ctext x="200" y="100" text-anchor="middle" fill="white" font-size="24" font-family="Arial"%3E旅行摄影%3C/text%3E%3Ctext x="200" y="140" text-anchor="middle" fill="%23ffffff99" font-size="16" font-family="Arial"%3E精彩瞬间%3C/text%3E%3C/svg%3E', 0, 0, 0.00, 7650, 612, 189, 1);

-- 插入关注数据
INSERT INTO follows (user_id, creator_id) VALUES
(5, 1), (5, 2), (5, 3),
(6, 1), (6, 2),
(7, 2), (7, 3),
(8, 1);

-- 插入打赏记录
INSERT INTO tips (user_id, creator_id, work_id, amount, message) VALUES
(5, 1, 1, 50.00, '内容太棒了，支持一下！'),
(5, 2, 6, 100.00, '被您的故事感动了'),
(6, 1, 3, 20.00, '对新手很有帮助'),
(7, 2, 4, 30.00, '学到了很多'),
(7, 3, 7, 50.00, '照片拍得太美了'),
(8, 1, 1, 10.00, '支持');

-- 插入评论数据
INSERT INTO comments (work_id, user_id, parent_id, content, like_count) VALUES
(1, 5, 0, '总结得很全面，正好最近想换手机，参考一下！', 23),
(1, 6, 0, '第三款确实不错，已经入手了', 15),
(1, 7, 1, '我也在纠结要不要买', 5),
(4, 5, 0, '光影处理讲得很清楚，受益匪浅', 18),
(4, 8, 0, '期待更多教程', 8),
(6, 5, 0, '阿华老师的故事太励志了！', 45),
(6, 6, 0, '坚持梦想真的很重要', 32),
(6, 7, 6, '同意楼上', 12),
(7, 7, 0, '这张日出照太震撼了！', 28),
(7, 8, 0, '请问是在哪里拍的？', 6),
(7, 5, 10, '应该是在新疆吧', 3);

-- 插入购买记录
INSERT INTO purchases (user_id, work_id, amount) VALUES
(5, 2, 9.90),
(5, 5, 29.90),
(6, 2, 9.90),
(6, 8, 19.90),
(7, 5, 29.90),
(8, 2, 9.90);

-- 插入点赞记录
INSERT INTO likes (user_id, target_id, target_type) VALUES
(5, 1, 1), (5, 4, 1), (5, 6, 1), (5, 7, 1),
(6, 1, 1), (6, 3, 1), (6, 6, 1),
(7, 4, 1), (7, 5, 1), (7, 6, 1), (7, 9, 1),
(8, 1, 1), (8, 7, 1),
(5, 1, 2), (5, 4, 2),
(6, 1, 2), (6, 6, 2),
(7, 6, 2), (7, 9, 2),
(8, 9, 2);
