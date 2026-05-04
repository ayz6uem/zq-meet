CREATE DATABASE IF NOT EXISTS meeting_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE meeting_system;

CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    department VARCHAR(100) COMMENT '部门',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色：USER-普通用户，ADMIN-管理员',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_username (username),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS meeting_room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会议室ID',
    name VARCHAR(100) NOT NULL COMMENT '会议室名称',
    building VARCHAR(100) COMMENT '所在楼栋',
    floor INT COMMENT '所在楼层',
    capacity INT NOT NULL COMMENT '容纳人数',
    equipment JSON COMMENT '设备列表',
    images JSON COMMENT '实景图片URL列表',
    status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE-可用，MAINTENANCE-维护中，DISABLED-已禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_building_floor (building, floor),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

CREATE TABLE IF NOT EXISTS room_equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '设备ID',
    room_id BIGINT NOT NULL COMMENT '会议室ID',
    equipment_type VARCHAR(50) NOT NULL COMMENT '设备类型',
    brand VARCHAR(100) COMMENT '品牌',
    model VARCHAR(100) COMMENT '型号',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态：NORMAL-正常，FAULTY-故障，MAINTENANCE-维护中',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_room_id (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室设备表';

CREATE TABLE IF NOT EXISTS room_booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    room_id BIGINT NOT NULL COMMENT '会议室ID',
    organizer_id BIGINT NOT NULL COMMENT '组织者ID',
    title VARCHAR(200) NOT NULL COMMENT '会议标题',
    description TEXT COMMENT '会议描述',
    meeting_type VARCHAR(20) DEFAULT 'REGULAR' COMMENT '会议类型',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    attendee_ids JSON COMMENT '参会人ID列表',
    attendee_count INT DEFAULT 0 COMMENT '参会人数',
    status VARCHAR(20) DEFAULT 'CONFIRMED' COMMENT '预约状态',
    recurring_rule JSON COMMENT '周期性会议规则',
    check_in_code VARCHAR(6) COMMENT '6位签到码',
    parent_id BIGINT COMMENT '周期性会议父ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_room_id (room_id),
    INDEX idx_organizer_id (organizer_id),
    INDEX idx_start_time (start_time),
    INDEX idx_status (status),
    INDEX idx_check_in_code (check_in_code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议预约表';

CREATE TABLE IF NOT EXISTS attendee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '参会记录ID',
    booking_id BIGINT NOT NULL COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '参会状态',
    responded_at DATETIME COMMENT '回复时间',
    check_in_at DATETIME COMMENT '签到时间',
    check_in_method VARCHAR(20) COMMENT '签到方式',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_booking_user (booking_id, user_id),
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参会人表';

CREATE TABLE IF NOT EXISTS booking_blackout (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    room_id BIGINT NOT NULL COMMENT '会议室ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    reason VARCHAR(200) COMMENT '原因',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_room_id (room_id),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不可预约时段表';

CREATE TABLE IF NOT EXISTS check_in_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '签到记录ID',
    booking_id BIGINT NOT NULL COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    check_in_at DATETIME NOT NULL COMMENT '签到时间',
    check_in_method VARCHAR(20) COMMENT '签到方式',
    device_info VARCHAR(200) COMMENT '设备信息',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_booking_user (booking_id, user_id),
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

INSERT INTO user (username, password, name, email, phone, department, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin@example.com', '13800138001', 'IT部', 'ADMIN'),
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三', 'zhangsan@example.com', '13800138002', '研发部', 'USER'),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四', 'lisi@example.com', '13800138003', '产品部', 'USER'),
('wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五', 'wangwu@example.com', '13800138004', '市场部', 'USER');

INSERT INTO meeting_room (name, building, floor, capacity, equipment, images, status) VALUES
('第一会议室', 'A座', 1, 10, '["PROJECTOR", "WHITEBOARD"]', '["/images/room1.jpg"]', 'AVAILABLE'),
('第二会议室', 'A座', 1, 20, '["PROJECTOR", "WHITEBOARD", "VIDEO_CONF", "SPEAKER"]', '["/images/room2.jpg"]', 'AVAILABLE'),
('培训室', 'A座', 2, 50, '["PROJECTOR", "SPEAKER"]', '["/images/training.jpg"]', 'AVAILABLE'),
('第三会议室', 'B座', 3, 8, '["WHITEBOARD"]', '["/images/room3.jpg"]', 'AVAILABLE'),
('董事会议室', 'B座', 5, 30, '["PROJECTOR", "WHITEBOARD", "VIDEO_CONF", "SPEAKER"]', '["/images/boardroom.jpg"]', 'AVAILABLE');

INSERT INTO room_equipment (room_id, equipment_type, brand, model, status) VALUES
(1, 'PROJECTOR', 'EPSON', 'CB-X50', 'NORMAL'),
(1, 'WHITEBOARD', '得力', '80x120', 'NORMAL'),
(2, 'PROJECTOR', 'EPSON', 'CB-U50', 'NORMAL'),
(2, 'WHITEBOARD', '得力', '100x150', 'NORMAL'),
(2, 'VIDEO_CONF', 'Polycom', 'Group 500', 'NORMAL'),
(2, 'SPEAKER', 'BOSE', 'SoundTouch 300', 'NORMAL'),
(3, 'PROJECTOR', 'EPSON', 'CB-L500', 'NORMAL'),
(3, 'SPEAKER', 'JBL', 'Xtreme 3', 'NORMAL'),
(4, 'WHITEBOARD', '得力', '80x120', 'NORMAL'),
(5, 'PROJECTOR', 'EPSON', 'CB-L1070U', 'NORMAL'),
(5, 'WHITEBOARD', '得力', '120x200', 'NORMAL'),
(5, 'VIDEO_CONF', 'Cisco', 'Webex Room Kit Pro', 'NORMAL'),
(5, 'SPEAKER', 'Bose', 'Lifestyle 650', 'NORMAL');
