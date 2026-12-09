-- =============================================================
-- 数码潮玩盲盒系统（网站）数据库初始化脚本
-- 数据库：digital_blindbox（独立新建库，请勿复用其他数据库）
-- 说明：执行后自动创建 6 张表并写入管理员、测试用户、轮播图、盲盒种子数据
-- =============================================================

CREATE DATABASE IF NOT EXISTS digital_blindbox
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE digital_blindbox;

DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS box_record;
DROP TABLE IF EXISTS user_order;
DROP TABLE IF EXISTS sys_banner;
DROP TABLE IF EXISTS box_info;
DROP TABLE IF EXISTS sys_user;

-- 1. 用户表
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（MD5）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常，0 禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 2. 盲盒商品表
CREATE TABLE box_info (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    box_name    VARCHAR(100)  NOT NULL COMMENT '盲盒名称',
    series      VARCHAR(50)   DEFAULT NULL COMMENT '所属系列',
    price       DECIMAL(10,2) NOT NULL COMMENT '售价',
    cover_img   VARCHAR(255)  NOT NULL COMMENT '封面图片地址',
    stock       INT           NOT NULL DEFAULT 0 COMMENT '库存',
    description VARCHAR(500)  DEFAULT NULL COMMENT '商品描述',
    status      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1 上架，0 下架',
    create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    PRIMARY KEY (id),
    KEY idx_series (series),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '盲盒商品表';

-- 3. 轮播图表
CREATE TABLE sys_banner (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    image_url   VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_sort (sort)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '首页轮播图表';

-- 4. 订单表
CREATE TABLE user_order (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no         VARCHAR(32)   NOT NULL COMMENT '订单号',
    user_id          BIGINT        NOT NULL COMMENT '下单用户 ID',
    total_amount     DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status           TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0 待发货，1 已发货，2 已完成，3 已取消',
    receiver_name    VARCHAR(50)   NOT NULL COMMENT '收货人',
    receiver_phone   VARCHAR(20)   NOT NULL COMMENT '收货手机号',
    receiver_address VARCHAR(255)  NOT NULL COMMENT '收货地址',
    create_time      DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    ship_time        DATETIME      DEFAULT NULL COMMENT '发货时间',
    finish_time      DATETIME      DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单表';

-- 5. 抽盒记录表（盒柜）
CREATE TABLE box_record (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT        NOT NULL COMMENT '抽盒用户 ID',
    box_id      BIGINT        NOT NULL COMMENT '盲盒 ID',
    box_name    VARCHAR(100)  NOT NULL COMMENT '盲盒名称快照',
    cover_img   VARCHAR(255)  NOT NULL COMMENT '封面快照',
    price       DECIMAL(10,2) NOT NULL COMMENT '价格快照',
    order_id    BIGINT        DEFAULT NULL COMMENT '关联订单 ID',
    status      TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0 在盒柜，1 已申请发货，2 已发货',
    draw_time   DATETIME      NOT NULL COMMENT '抽盒时间',
    create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_box_id (box_id),
    KEY idx_order_id (order_id),
    KEY idx_status (status),
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_record_box FOREIGN KEY (box_id) REFERENCES box_info (id),
    CONSTRAINT fk_record_order FOREIGN KEY (order_id) REFERENCES user_order (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '抽盒记录表';

-- 6. 后台操作日志表
CREATE TABLE sys_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    operation   VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
    method      VARCHAR(200) DEFAULT NULL COMMENT '目标方法',
    request_uri VARCHAR(255) DEFAULT NULL COMMENT '请求地址',
    params      TEXT         COMMENT '请求参数',
    ip          VARCHAR(64)  DEFAULT NULL COMMENT '客户端 IP',
    cost_time   BIGINT       DEFAULT 0 COMMENT '耗时（毫秒）',
    status      TINYINT      DEFAULT 1 COMMENT '状态：1 成功，0 失败',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台操作日志表';

-- =============================================================
-- 种子数据
-- 管理员：admin / admin123
-- 测试用户：user / 123456
-- =============================================================
INSERT INTO sys_user (username, password, nickname, phone, role, status)
VALUES ('admin', '0192023a7bbd73250516f069df18b500', '盲盒管理员', '13800000000', 'ADMIN', 1),
       ('user', 'e10adc3949ba59abbe56e057f20f883e', '潮玩玩家', '13900000000', 'USER', 1);

INSERT INTO sys_banner (title, image_url, sort, status)
VALUES ('数码潮玩 · 新品首发', '/images/banner1.svg', 1, 1),
       ('隐藏款概率 UP · 欧气满满', '/images/banner2.svg', 2, 1),
       ('潮玩嘉年华 · 抽盒赢限定', '/images/banner3.svg', 3, 1);

INSERT INTO box_info (box_name, series, price, cover_img, stock, description, status)
VALUES ('赛博机甲·霓虹突击', '赛博朋克', 69.00, '/images/box1.svg', 120, '霓虹涂装机甲，随机掉落隐藏配色。', 1),
       ('星际漫游·月面基地', '太空探索', 79.00, '/images/box2.svg', 80, '月面基地场景手办，附赠星图卡。', 1),
       ('像素冒险·8-bit 英雄', '像素游戏', 59.00, '/images/box3.svg', 150, '复古像素风英雄，隐藏款为金色勇者。', 1),
       ('机械萌宠·合金柴犬', '机械萌宠', 89.00, '/images/box4.svg', 60, '合金材质机械柴犬，关节可动。', 1),
       ('深海奇遇·荧光水母', '深海秘境', 69.00, '/images/box5.svg', 90, '夜光荧光水母，附赠深海背景卡。', 1),
       ('国潮机甲·青铜战魂', '国潮机甲', 99.00, '/images/box6.svg', 40, '青铜纹样国潮机甲，限定编号。', 1),
       ('电路精灵·芯片小怪', '电子精灵', 49.00, '/images/box7.svg', 200, '芯片造型小怪，桌面摆件首选。', 1),
       ('未来都市·悬浮跑车', '未来都市', 129.00, '/images/box8.svg', 30, '悬浮跑车模型，隐藏款为透明限定版。', 1);
