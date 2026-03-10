SET NAMES utf8mb4;

DROP TABLE IF EXISTS `mt_work_order`;
CREATE TABLE `mt_work_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `work_order_id` VARCHAR(64) NOT NULL,
  `reporter_name` VARCHAR(64) NOT NULL,
  `reporter_phone` VARCHAR(32) DEFAULT '',
  `fault_location` VARCHAR(128) NOT NULL,
  `fault_device` VARCHAR(128) DEFAULT '',
  `fault_type` VARCHAR(32) NOT NULL,
  `urgency_level` VARCHAR(32) NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `maintenance_unit` VARCHAR(64) DEFAULT '',
  `expected_completion_time` DATETIME DEFAULT NULL,
  `high_priority` TINYINT(1) DEFAULT 0,
  `create_by` VARCHAR(64) DEFAULT '',
  `create_time` DATETIME DEFAULT NULL,
  `update_by` VARCHAR(64) DEFAULT '',
  `update_time` DATETIME DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mt_work_order_no` (`work_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `mt_work_order` (
  `id`,
  `work_order_id`,
  `reporter_name`,
  `reporter_phone`,
  `fault_location`,
  `fault_device`,
  `fault_type`,
  `urgency_level`,
  `status`,
  `maintenance_unit`,
  `expected_completion_time`,
  `high_priority`,
  `create_by`,
  `create_time`,
  `update_by`,
  `update_time`,
  `remark`
) VALUES
(1, 'WO-2026-001', 'Zhang San', '138****8888', 'Power Room A1', 'Switch Cabinet', 'device', 'urgent', 'pending', '', '2026-03-09 18:00:00', 1, 'admin', '2026-03-09 08:30:00', '', NULL, 'Pending assignment'),
(2, 'WO-2026-002', 'Li Si', '139****6666', 'Pump Room B1', 'Water Pump', 'pipe', 'urgent', 'processing', 'ops', '2026-03-10 12:00:00', 1, 'admin', '2026-03-09 09:15:00', 'admin', '2026-03-09 09:40:00', 'Leak handling in progress'),
(3, 'WO-2026-003', 'Wang Wu', '137****2222', 'Dormitory 2', 'Lighting Circuit', 'circuit', 'normal', 'finished', 'vendor', '2026-03-08 15:30:00', 0, 'admin', '2026-03-08 08:20:00', 'admin', '2026-03-08 15:10:00', 'Circuit recovered'),
(4, 'WO-2026-004', 'Zhao Liu', '136****0000', 'Office Lobby', 'Outdoor AC Unit', 'other', 'normal', 'acceptance', 'ops', '2026-03-11 17:30:00', 0, 'admin', '2026-03-09 10:05:00', 'admin', '2026-03-09 13:10:00', 'Waiting for acceptance'),
(5, 'WO-2026-005', 'Qian Qi', '135****1234', 'Canteen Kitchen', 'Water Valve', 'facility', 'critical', 'pending', '', '2026-03-09 20:00:00', 1, 'admin', '2026-03-09 11:20:00', '', NULL, 'Business impacted'),
(6, 'WO-2026-006', 'Sun Ba', '188****5678', 'R&D Floor 5', 'Access Controller', 'device', 'normal', 'processing', 'vendor', '2026-03-12 14:00:00', 0, 'admin', '2026-03-09 11:45:00', 'admin', '2026-03-09 14:30:00', 'Controller offline'),
(7, 'WO-2026-007', 'Zhou Jiu', '186****0101', 'Warehouse 1', 'Distribution Box', 'circuit', 'urgent', 'finished', 'ops', '2026-03-07 19:00:00', 0, 'admin', '2026-03-07 09:00:00', 'admin', '2026-03-07 17:40:00', 'Breaker replaced'),
(8, 'WO-2026-008', 'Wu Shi', '185****2020', 'Parking Entrance', 'Gate Controller', 'facility', 'normal', 'pending', '', '2026-03-13 10:30:00', 0, 'admin', '2026-03-09 12:05:00', '', NULL, 'Gate lift abnormal'),
(9, 'WO-2026-009', 'Zheng Shiyi', '183****3030', 'Office 3F', 'Fresh Air Unit', 'device', 'critical', 'acceptance', 'vendor', '2026-03-10 09:00:00', 1, 'admin', '2026-03-08 16:15:00', 'admin', '2026-03-09 08:50:00', 'Motor replaced'),
(10, 'WO-2026-010', 'Wang Shier', '182****4040', 'Lobby 1F', 'Broadcast System', 'other', 'normal', 'processing', 'ops', '2026-03-12 18:30:00', 0, 'admin', '2026-03-09 12:30:00', 'admin', '2026-03-09 15:00:00', 'Audio noise diagnosis'),
(11, 'WO-2026-011', 'Feng Shisan', '181****5050', 'Hot Water Room', 'Heat Pump', 'pipe', 'urgent', 'pending', '', '2026-03-10 08:30:00', 1, 'admin', '2026-03-09 13:05:00', '', NULL, 'Hot water unstable'),
(12, 'WO-2026-012', 'Chen Shisi', '180****6060', 'Server Room B', 'UPS Module', 'device', 'critical', 'processing', 'ops', '2026-03-09 22:00:00', 1, 'admin', '2026-03-09 13:40:00', 'admin', '2026-03-09 14:05:00', 'UPS alarm processing');
