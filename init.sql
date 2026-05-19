-- 创建数据库
CREATE DATABASE IF NOT EXISTS aiTest DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE aiTest;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入默认测试用户，密码为 123456（BCrypt加密）
INSERT INTO `user` (`username`, `password`, `email`) VALUES
('admin', '$2a$12$FNz6xsi0rI8PmWjoEZwxH.tXc8STi2cnst9L.YFxqofXwtS2tLxeu', 'admin@test.com');

-- 采购类目配置表
CREATE TABLE IF NOT EXISTS `procurement_category_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_code` VARCHAR(50) NOT NULL COMMENT '采购类目编码',
    `category_name` VARCHAR(100) NOT NULL COMMENT '采购类目名称',
    `handover_form_required` TINYINT NOT NULL DEFAULT 0 COMMENT '残次品报废交接表是否必填(0否1是)',
    `application_form_required` TINYINT NOT NULL DEFAULT 0 COMMENT '残次品报废申请表是否必填',
    `scrap_record_required` TINYINT NOT NULL DEFAULT 0 COMMENT '残次品报废记录是否必填',
    `inventory_ledger_required` TINYINT NOT NULL DEFAULT 0 COMMENT '残次品库存台账是否必填',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购类目配置表';

-- 生产过程工单表
CREATE TABLE IF NOT EXISTS `production_process_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '工单号',
    `status` VARCHAR(20) NOT NULL DEFAULT '待提交' COMMENT '状态:待提交/待确认/已完成',
    `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `creator_type` VARCHAR(20) NOT NULL DEFAULT 'supplier' COMMENT '创建人类型:supplier/procurement',
    `creator_name` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_status` (`status`),
    KEY `idx_supplier_code` (`supplier_code`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产过程工单表';

-- 报废信息行表
CREATE TABLE IF NOT EXISTS `production_process_scrap_line` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '关联工单ID',
    `line_no` INT NOT NULL DEFAULT 1 COMMENT '行号',
    `category_code` VARCHAR(50) NOT NULL COMMENT '采购类目编码',
    `category_name` VARCHAR(100) NOT NULL COMMENT '采购类目名称',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报废信息行表';

-- 工单附件表
CREATE TABLE IF NOT EXISTS `production_process_attachment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '关联工单ID',
    `scrap_line_id` BIGINT NOT NULL COMMENT '关联报废行ID',
    `file_type` VARCHAR(30) NOT NULL COMMENT '文件类型:handover_form/application_form/scrap_record/inventory_ledger',
    `file_name` VARCHAR(200) NOT NULL COMMENT '文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(bytes)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_scrap_line_id` (`scrap_line_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单附件表';

-- 插入测试采购类目配置
INSERT INTO `procurement_category_config` (`category_code`, `category_name`, `handover_form_required`, `application_form_required`, `scrap_record_required`, `inventory_ledger_required`) VALUES
('CAT001', '电子元器件', 1, 1, 0, 0),
('CAT002', '五金配件', 1, 0, 1, 0),
('CAT003', '塑料制品', 0, 1, 0, 1);
