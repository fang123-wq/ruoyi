SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS `add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `add_column_if_missing`(
    IN in_table_name VARCHAR(64),
    IN in_column_name VARCHAR(64),
    IN in_ddl LONGTEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = in_table_name
          AND COLUMN_NAME = in_column_name
    ) THEN
        SET @ddl = in_ddl;
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL add_column_if_missing('mt_work_order', 'report_type', "ALTER TABLE `mt_work_order` ADD COLUMN `report_type` VARCHAR(32) DEFAULT 'user' AFTER `work_order_id`");
CALL add_column_if_missing('mt_work_order', 'reporter_user_id', "ALTER TABLE `mt_work_order` ADD COLUMN `reporter_user_id` BIGINT DEFAULT NULL AFTER `report_type`");
CALL add_column_if_missing('mt_work_order', 'reporter_dept_id', "ALTER TABLE `mt_work_order` ADD COLUMN `reporter_dept_id` BIGINT DEFAULT NULL AFTER `reporter_user_id`");
CALL add_column_if_missing('mt_work_order', 'reporter_dept_name', "ALTER TABLE `mt_work_order` ADD COLUMN `reporter_dept_name` VARCHAR(128) DEFAULT '' AFTER `reporter_dept_id`");
CALL add_column_if_missing('mt_work_order', 'emergency_contact', "ALTER TABLE `mt_work_order` ADD COLUMN `emergency_contact` VARCHAR(64) DEFAULT '' AFTER `reporter_phone`");
CALL add_column_if_missing('mt_work_order', 'fault_description', "ALTER TABLE `mt_work_order` ADD COLUMN `fault_description` TEXT AFTER `fault_type`");
CALL add_column_if_missing('mt_work_order', 'discovery_time', "ALTER TABLE `mt_work_order` ADD COLUMN `discovery_time` DATETIME DEFAULT NULL AFTER `fault_description`");
CALL add_column_if_missing('mt_work_order', 'impact_scope', "ALTER TABLE `mt_work_order` ADD COLUMN `impact_scope` VARCHAR(32) DEFAULT 'minor' AFTER `discovery_time`");
CALL add_column_if_missing('mt_work_order', 'root_cause_analysis', "ALTER TABLE `mt_work_order` ADD COLUMN `root_cause_analysis` TEXT AFTER `impact_scope`");
CALL add_column_if_missing('mt_work_order', 'priority_level', "ALTER TABLE `mt_work_order` ADD COLUMN `priority_level` VARCHAR(32) DEFAULT 'medium' AFTER `root_cause_analysis`");
CALL add_column_if_missing('mt_work_order', 'fault_images', "ALTER TABLE `mt_work_order` ADD COLUMN `fault_images` TEXT AFTER `priority_level`");
CALL add_column_if_missing('mt_work_order', 'repair_images', "ALTER TABLE `mt_work_order` ADD COLUMN `repair_images` TEXT AFTER `fault_images`");
CALL add_column_if_missing('mt_work_order', 'maintenance_dept_id', "ALTER TABLE `mt_work_order` ADD COLUMN `maintenance_dept_id` BIGINT DEFAULT NULL AFTER `status`");
CALL add_column_if_missing('mt_work_order', 'leader_user_id', "ALTER TABLE `mt_work_order` ADD COLUMN `leader_user_id` BIGINT DEFAULT NULL AFTER `maintenance_unit`");
CALL add_column_if_missing('mt_work_order', 'leader_name', "ALTER TABLE `mt_work_order` ADD COLUMN `leader_name` VARCHAR(64) DEFAULT '' AFTER `leader_user_id`");
CALL add_column_if_missing('mt_work_order', 'maintenance_user_id', "ALTER TABLE `mt_work_order` ADD COLUMN `maintenance_user_id` BIGINT DEFAULT NULL AFTER `leader_name`");
CALL add_column_if_missing('mt_work_order', 'maintenance_user_name', "ALTER TABLE `mt_work_order` ADD COLUMN `maintenance_user_name` VARCHAR(64) DEFAULT '' AFTER `maintenance_user_id`");
CALL add_column_if_missing('mt_work_order', 'accept_user_id', "ALTER TABLE `mt_work_order` ADD COLUMN `accept_user_id` BIGINT DEFAULT NULL AFTER `maintenance_user_name`");
CALL add_column_if_missing('mt_work_order', 'accept_user_name', "ALTER TABLE `mt_work_order` ADD COLUMN `accept_user_name` VARCHAR(64) DEFAULT '' AFTER `accept_user_id`");
CALL add_column_if_missing('mt_work_order', 'maintenance_type', "ALTER TABLE `mt_work_order` ADD COLUMN `maintenance_type` VARCHAR(64) DEFAULT '' AFTER `accept_user_name`");
CALL add_column_if_missing('mt_work_order', 'assign_time', "ALTER TABLE `mt_work_order` ADD COLUMN `assign_time` DATETIME DEFAULT NULL AFTER `maintenance_type`");
CALL add_column_if_missing('mt_work_order', 'finish_time', "ALTER TABLE `mt_work_order` ADD COLUMN `finish_time` DATETIME DEFAULT NULL AFTER `expected_completion_time`");
CALL add_column_if_missing('mt_work_order', 'accept_time', "ALTER TABLE `mt_work_order` ADD COLUMN `accept_time` DATETIME DEFAULT NULL AFTER `finish_time`");
CALL add_column_if_missing('mt_work_order', 'close_time', "ALTER TABLE `mt_work_order` ADD COLUMN `close_time` DATETIME DEFAULT NULL AFTER `accept_time`");
CALL add_column_if_missing('mt_work_order', 'labor_cost', "ALTER TABLE `mt_work_order` ADD COLUMN `labor_cost` DECIMAL(10,2) DEFAULT 0.00 AFTER `close_time`");
CALL add_column_if_missing('mt_work_order', 'material_cost', "ALTER TABLE `mt_work_order` ADD COLUMN `material_cost` DECIMAL(10,2) DEFAULT 0.00 AFTER `labor_cost`");
CALL add_column_if_missing('mt_work_order', 'extra_cost', "ALTER TABLE `mt_work_order` ADD COLUMN `extra_cost` DECIMAL(10,2) DEFAULT 0.00 AFTER `material_cost`");
CALL add_column_if_missing('mt_work_order', 'total_cost', "ALTER TABLE `mt_work_order` ADD COLUMN `total_cost` DECIMAL(10,2) DEFAULT 0.00 AFTER `extra_cost`");
CALL add_column_if_missing('mt_work_order', 'materials_json', "ALTER TABLE `mt_work_order` ADD COLUMN `materials_json` LONGTEXT AFTER `total_cost`");
CALL add_column_if_missing('mt_work_order', 'progress_json', "ALTER TABLE `mt_work_order` ADD COLUMN `progress_json` LONGTEXT AFTER `materials_json`");

DROP PROCEDURE IF EXISTS `add_column_if_missing`;

UPDATE `mt_work_order`
SET
  `report_type` = IFNULL(NULLIF(`report_type`, ''), 'user'),
  `reporter_user_id` = IFNULL(`reporter_user_id`, 1),
  `reporter_dept_id` = IFNULL(`reporter_dept_id`, 103),
  `reporter_dept_name` = IFNULL(NULLIF(`reporter_dept_name`, ''), '研发部门'),
  `emergency_contact` = IFNULL(NULLIF(`emergency_contact`, ''), `reporter_name`),
  `fault_description` = IFNULL(NULLIF(`fault_description`, ''), CONCAT('Device: ', IFNULL(NULLIF(`fault_device`, ''), 'Unknown'), '; please handle ASAP.')),
  `discovery_time` = IFNULL(`discovery_time`, `create_time`),
  `impact_scope` = IFNULL(NULLIF(`impact_scope`, ''), 'minor'),
  `priority_level` = IFNULL(NULLIF(`priority_level`, ''), IF(`high_priority` = 1, 'high', 'medium')),
  `maintenance_dept_id` = IFNULL(`maintenance_dept_id`, CASE WHEN `maintenance_unit` = 'ops' THEN 107 ELSE NULL END),
  `leader_name` = IFNULL(NULLIF(`leader_name`, ''), CASE WHEN `maintenance_unit` <> '' THEN 'admin' ELSE '' END),
  `maintenance_user_name` = IFNULL(NULLIF(`maintenance_user_name`, ''), CASE WHEN `maintenance_unit` <> '' THEN 'admin' ELSE '' END),
  `maintenance_type` = IFNULL(NULLIF(`maintenance_type`, ''), 'onsite'),
  `assign_time` = IFNULL(`assign_time`, CASE WHEN `maintenance_unit` <> '' THEN `update_time` ELSE NULL END),
  `finish_time` = IFNULL(`finish_time`, CASE WHEN `status` IN ('finished', 'acceptance', 'closed') THEN `update_time` ELSE NULL END),
  `accept_time` = IFNULL(`accept_time`, CASE WHEN `status` = 'finished' THEN `update_time` ELSE NULL END),
  `close_time` = IFNULL(`close_time`, CASE WHEN `status` = 'closed' THEN `update_time` ELSE NULL END),
  `labor_cost` = IFNULL(`labor_cost`, 0.00),
  `material_cost` = IFNULL(`material_cost`, 0.00),
  `extra_cost` = IFNULL(`extra_cost`, 0.00),
  `total_cost` = IFNULL(`total_cost`, IFNULL(`labor_cost`, 0.00) + IFNULL(`material_cost`, 0.00) + IFNULL(`extra_cost`, 0.00)),
  `materials_json` = IFNULL(`materials_json`, '[]'),
  `progress_json` = IFNULL(`progress_json`, '[]')
WHERE 1 = 1;

INSERT INTO `sys_menu` (
  `menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`,
  `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`
)
SELECT 2007, '维修上报', 2000, 2, 'report', 'maintenance/report/index', '', '', 1, 0, 'C', '0', '0', 'maintenance:report:add', 'edit', 'admin', SYSDATE(), '', NULL, '维修上报菜单'
FROM dual
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2007);

INSERT INTO `sys_menu` (
  `menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`,
  `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`
)
SELECT 2008, '工单详情', 2001, 9, 'detail', 'maintenance/workorder/detail/index', '', '', 1, 0, 'C', '1', '0', 'maintenance:workorder:query', 'guide', 'admin', SYSDATE(), '', NULL, '工单详情隐藏菜单'
FROM dual
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2008);
