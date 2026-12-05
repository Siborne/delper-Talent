SET NAMES utf8mb4;

CREATE TABLE department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL UNIQUE,
  manager_employee_id BIGINT NULL,
  description VARCHAR(512) NULL,
  allow_manager_salary_view BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE employee (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  emp_no VARCHAR(16) NOT NULL UNIQUE,
  name VARCHAR(64) NOT NULL,
  gender VARCHAR(16) NOT NULL,
  birth_date DATE NULL,
  phone VARCHAR(32) NULL,
  email VARCHAR(128) NULL,
  department_id BIGINT NOT NULL,
  position_type VARCHAR(32) NOT NULL,
  hire_date DATE NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
  base_salary DECIMAL(12,2) NOT NULL,
  avatar_url VARCHAR(512) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  employee_id BIGINT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_employee (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE performance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  month CHAR(7) NOT NULL,
  score DECIMAL(5,2) NOT NULL,
  grade VARCHAR(4) NOT NULL,
  reviewer_user_id BIGINT NOT NULL,
  comment VARCHAR(512) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_performance_employee_month (employee_id, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE salary_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  month CHAR(7) NOT NULL,
  base_salary DECIMAL(12,2) NOT NULL,
  position_allowance DECIMAL(12,2) NOT NULL,
  performance_pay DECIMAL(12,2) NOT NULL,
  gross_salary DECIMAL(12,2) NOT NULL,
  social_insurance DECIMAL(12,2) NOT NULL,
  taxable_income DECIMAL(12,2) NOT NULL,
  tax DECIMAL(12,2) NOT NULL,
  net_salary DECIMAL(12,2) NOT NULL,
  performance_missing BOOLEAN NOT NULL DEFAULT FALSE,
  adjustment DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  adjustment_reason VARCHAR(256) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_salary_employee_month (employee_id, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE salary_adjustment_request (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  current_salary DECIMAL(12,2) NOT NULL,
  target_salary DECIMAL(12,2) NOT NULL,
  reason VARCHAR(512) NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING_MANAGER',
  submitter_user_id BIGINT NULL,
  manager_user_id BIGINT NULL,
  manager_comment VARCHAR(256) NULL,
  manager_reviewed_at DATETIME NULL,
  hr_user_id BIGINT NULL,
  hr_comment VARCHAR(256) NULL,
  hr_reviewed_at DATETIME NULL,
  revoked_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO department (id, name, manager_employee_id) VALUES
  (1, '研发部', 1),
  (2, '产品部', 2),
  (3, '行政部', NULL);

INSERT INTO employee (id, emp_no, name, gender, department_id, position_type, hire_date, status, base_salary) VALUES
  (1, 'EMP0001', '陈默', 'MALE', 1, 'DEVELOPER', '2021-07-01', 'ACTIVE', 18000.00),
  (2, 'EMP0002', '林晓', 'FEMALE', 2, 'PRODUCT_MANAGER', '2022-03-15', 'ACTIVE', 16000.00),
  (3, 'EMP0003', '周岚', 'FEMALE', 1, 'TESTER', '2023-06-01', 'ACTIVE', 12000.00),
  (4, 'EMP0004', '许安', 'MALE', 3, 'ADMIN_STAFF', '2020-09-01', 'ACTIVE', 9000.00),
  (5, 'EMP0005', '方舟', 'FEMALE', 3, 'ADMIN_STAFF', '2020-04-20', 'ACTIVE', 12000.00),
  (6, 'EMP0006', '苏晴', 'FEMALE', 3, 'ADMIN_STAFF', '2021-03-01', 'ACTIVE', 9000.00);

INSERT INTO sys_user (id, username, password_hash, display_name, role, employee_id) VALUES
  (1, 'admin', '$2b$12$1LqaqMhJtydEpFbATBNo0.304Nn5rBhJFhe6jGb3GAkHmC8smEh4G', '系统管理员 方舟', 'ADMIN', 5),
  (2, 'hr', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', 'HR 苏晴', 'HR', 6),
  (3, 'manager', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '研发经理 陈默', 'MANAGER', 1),
  (4, 'employee', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '测试 周岚', 'EMPLOYEE', 3);

INSERT INTO performance (employee_id, month, score, grade, reviewer_user_id, comment) VALUES
  (1, '2026-12', 92.00, 'S', 2, '核心模块交付稳定'),
  (2, '2026-12', 85.00, 'A', 2, '需求梳理清晰'),
  (3, '2026-12', 76.00, 'B', 1, '测试覆盖提升'),
  (4, '2026-12', 88.00, 'A', 2, '行政支持及时');
