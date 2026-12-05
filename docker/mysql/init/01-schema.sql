SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS hrms
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE hrms;

CREATE TABLE IF NOT EXISTS department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL UNIQUE,
  manager_employee_id BIGINT NULL,
  description VARCHAR(512) NULL,
  allow_manager_salary_view BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS employee (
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
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_employee_department (department_id),
  INDEX idx_employee_status (status),
  INDEX idx_employee_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  employee_id BIGINT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_employee (employee_id),
  INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS performance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  month CHAR(7) NOT NULL,
  score DECIMAL(5,2) NOT NULL,
  grade VARCHAR(4) NOT NULL,
  reviewer_user_id BIGINT NOT NULL,
  comment VARCHAR(512) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_performance_employee_month (employee_id, month),
  INDEX idx_performance_month (month),
  INDEX idx_performance_grade (grade)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS salary_record (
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
  UNIQUE KEY uk_salary_employee_month (employee_id, month),
  INDEX idx_salary_month (month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS salary_adjustment_request (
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
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_raise_employee (employee_id),
  INDEX idx_raise_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
