-- =====================================================
-- 宿舍生活小管家 数据库初始化脚本（MySQL 8.0）
-- 包含：建表语句 + 演示测试数据
-- =====================================================

DROP DATABASE IF EXISTS dorm_manager;
CREATE DATABASE dorm_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE dorm_manager;

-- 宿舍表
CREATE TABLE dorm_info (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '宿舍主键',
    dorm_name   VARCHAR(50)  NOT NULL COMMENT '宿舍号',
    max_count   INT          DEFAULT 6 COMMENT '最大人数（6 人间）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍表';

-- 宿舍成员表
CREATE TABLE dorm_member (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id    INT NOT NULL COMMENT '所属宿舍',
    name       VARCHAR(50)  NOT NULL COMMENT '姓名',
    account    VARCHAR(50)  COMMENT '登录账号',
    student_no VARCHAR(30)  COMMENT '学号',
    major      VARCHAR(50)  COMMENT '专业',
    bed_no     VARCHAR(20)  COMMENT '床号',
    gender     VARCHAR(10)  COMMENT '性别',
    role       VARCHAR(20)  DEFAULT '成员' COMMENT '角色：舍长/成员',
    email      VARCHAR(50),
    phone      VARCHAR(20),
    join_time  DATE COMMENT '入住时间',
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍成员表';

-- 公共物资表
CREATE TABLE dorm_goods (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id     INT NOT NULL,
    name        VARCHAR(100) NOT NULL COMMENT '物资名称',
    num         INT DEFAULT 1 COMMENT '数量',
    spec        VARCHAR(50) COMMENT '规格',
    location    VARCHAR(100) COMMENT '存放位置',
    remark      VARCHAR(200) COMMENT '备注',
    create_time DATE COMMENT '登记时间',
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公共物资表';

-- 账单表
CREATE TABLE dorm_bill (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id     INT NOT NULL,
    name        VARCHAR(100) NOT NULL COMMENT '消费名称',
    category    VARCHAR(50) COMMENT '分类',
    money       DECIMAL(10,2) NOT NULL COMMENT '金额',
    payer       VARCHAR(50) COMMENT '付款人',
    split_count INT DEFAULT 6 COMMENT '分摊人数',
    bill_date   DATE NOT NULL COMMENT '消费日期',
    remark      VARCHAR(200),
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表';

-- 值日表
CREATE TABLE dorm_duty (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id     INT NOT NULL,
    duty_date   DATE COMMENT '值日日期',
    user_name   VARCHAR(50) COMMENT '当前实际值日人',
    origin_user VARCHAR(50) COMMENT '原始值日人（换班后保留，用于还班统计）',
    swap_reason VARCHAR(100) COMMENT '换班原因与操作流水',
    tasks       VARCHAR(200) COMMENT '值日事项',
    status      TINYINT DEFAULT 0 COMMENT '状态：0 未完成 1 已完成',
    finish_time DATETIME COMMENT '完成时间',
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='值日表';

-- 报修表
CREATE TABLE dorm_repair (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id     INT NOT NULL,
    title       VARCHAR(100) NOT NULL COMMENT '报修标题',
    type        VARCHAR(20) COMMENT '类型：水电/电器/门窗/家具/其他',
    content     TEXT COMMENT '报修详情',
    submit_user VARCHAR(50) COMMENT '提交人',
    submit_time DATETIME COMMENT '提交时间',
    status      TINYINT DEFAULT 0 COMMENT '状态：0 待处理 1 处理中 2 已处理',
    handler     VARCHAR(50) COMMENT '实际处理人',
    assignee    VARCHAR(50) COMMENT '系统按故障类型分派的受理方',
    expect_time DATETIME COMMENT '承诺响应时限',
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修表';

-- 公告表
CREATE TABLE dorm_notice (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    dorm_id INT NOT NULL,
    title   VARCHAR(200) NOT NULL COMMENT '公告内容',
    time    DATETIME COMMENT '发布时间',
    KEY idx_dorm (dorm_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 登录用户表
CREATE TABLE sys_user (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password   VARCHAR(100) NOT NULL COMMENT '密码',
    dorm_id    INT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录用户表';

-- =====================================================
-- 演示测试数据
-- =====================================================
INSERT INTO dorm_info (dorm_name, max_count) VALUES ('302宿舍', 6);
SET @dormId = 1;

INSERT INTO sys_user (username, password, dorm_id) VALUES ('stu1', '123456', @dormId);

INSERT INTO dorm_member (dorm_id, name, account, student_no, major, bed_no, gender, role, email, phone, join_time) VALUES
(@dormId, '张三', 'stu1', '20230101', '计算机科学与技术', '1号床', '男', '舍长', 'stu1@xx.edu.cn', '138****1001', '2025-09-01'),
(@dormId, '李四', 'stu2', '20230102', '计算机科学与技术', '2号床', '男', '成员', 'stu2@xx.edu.cn', '138****1002', '2025-09-01'),
(@dormId, '王五', 'stu3', '20230103', '软件工程',       '3号床', '男', '成员', 'stu3@xx.edu.cn', '138****1003', '2025-09-01'),
(@dormId, '赵六', 'stu4', '20230104', '软件工程',       '4号床', '男', '成员', 'stu4@xx.edu.cn', '138****1004', '2025-09-01'),
(@dormId, '孙七', 'stu5', '20230105', '人工智能',       '5号床', '男', '成员', 'stu5@xx.edu.cn', '138****1005', '2025-09-01'),
(@dormId, '周八', 'stu6', '20230106', '人工智能',       '6号床', '男', '成员', 'stu6@xx.edu.cn', '138****1006', '2025-09-01');

INSERT INTO dorm_goods (dorm_id, name, num, spec, location, remark, create_time) VALUES
(@dormId, '洗衣液', 2, '3kg/瓶', '阳台储物柜', '公共洗护用品', '2025-12-10'),
(@dormId, '抽纸',   3, '24包/箱', '客厅柜内',   '客厅共用',     '2025-12-12'),
(@dormId, '拖把',   1, '棉线拖把', '卫生间',     '卫生间使用',   '2025-12-08'),
(@dormId, '垃圾袋', 1, '50只/卷', '厨房挂钩',   '日常清洁',     '2025-12-15'),
(@dormId, '扫把',   1, '竹扫把',   '阳台',       '阳台清扫',     '2025-12-06');

INSERT INTO dorm_bill (dorm_id, name, category, money, payer, split_count, bill_date, remark) VALUES
(@dormId, '洗衣液',       '日用品', 24.00, '张三', 6, '2025-12-15', '公共洗护'),
(@dormId, '桶装水',       '饮食',   30.00, '李四', 6, '2025-12-16', '两周用量'),
(@dormId, '抽纸',         '日用品', 18.00, '王五', 6, '2025-12-17', '公共用纸'),
(@dormId, '垃圾袋',       '日用品', 10.00, '赵六', 6, '2025-12-18', '清洁用品'),
(@dormId, '公共清洁工具', '日用品', 15.00, '孙七', 6, '2025-12-19', '拖把扫把');

INSERT INTO dorm_duty (dorm_id, duty_date, user_name, origin_user, swap_reason, tasks, status, finish_time) VALUES
(@dormId, '2026-12-21', '张三', '张三', NULL, '扫地、拖地、倒垃圾', 1, '2026-12-21 21:30'),
(@dormId, '2026-12-22', '李四', '李四', NULL, '扫地、拖地、倒垃圾', 1, '2026-12-22 21:20'),
(@dormId, '2026-12-23', '王五', '王五', NULL, '扫地、拖地、倒垃圾', 1, '2026-12-23 21:40'),
(@dormId, '2026-12-24', '赵六', '赵六', NULL, '扫地、拖地、倒垃圾', 0, NULL),
(@dormId, '2026-12-25', '周八', '孙七', '临时有事（2026-12-20 10:00 由 孙七 换给 周八）', '扫地、拖地、倒垃圾', 0, NULL),
(@dormId, '2026-12-26', '孙七', '孙七', NULL, '扫地、拖地、倒垃圾', 0, NULL),
(@dormId, '2026-12-27', '李四', '李四', NULL, '扫地、拖地、倒垃圾', 0, NULL);

INSERT INTO dorm_repair (dorm_id, title, type, content, submit_user, submit_time, status, handler, assignee, expect_time) VALUES
(@dormId, '宿舍门锁松动', '门窗', '进门门锁晃动，关门后有时锁不上。', '张三', '2026-12-23 14:20', 0, NULL, '后勤维修班（宿管登记）', '2026-12-24 14:20'),
(@dormId, '阳台灯管闪烁', '电器', '阳台顶灯频繁闪烁，疑似接触不良。', '李四', '2026-12-23 10:05', 1, '后勤电工班 刘师傅', '后勤电工班', '2026-12-23 14:05'),
(@dormId, '水龙头漏水',   '水电', '洗手池水龙头滴水，已报修并更换。', '王五', '2026-12-22 09:40', 2, '后勤水电班 王师傅', '后勤水电班（宿管登记）', '2026-12-22 11:40');

INSERT INTO dorm_notice (dorm_id, title, time) VALUES
(@dormId, '本周日晚 8 点宿舍公共卫生检查，请提前打扫。', '2026-12-23 10:20'),
(@dormId, '冬季用电安全：禁止使用大功率电器，离开请断电。', '2026-12-22 15:40'),
(@dormId, '下月公共物资采购清单已公示，有需求请联系舍长。', '2026-12-21 09:10');
