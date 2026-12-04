SET NAMES utf8mb4;
USE hrms;

-- Demo accounts: admin/Admin123!, hr/Talent123!, manager/Talent123!, employee/Talent123!
INSERT INTO department (id, name, description)
VALUES
  (1, '研发部', '负责产品研发与交付'),
  (2, '产品部', '负责产品规划与设计'),
  (3, '行政部', '负责日常行政与人事支持')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO employee (id, emp_no, name, gender, birth_date, phone, email, department_id, position_type, hire_date, status, base_salary)
VALUES
  (1, 'EMP0001', '陈默', 'MALE', '1994-03-12', '13800000001', 'chen@talent.local', 1, 'DEVELOPER', '2021-07-01', 'ACTIVE', 18000.00),
  (2, 'EMP0002', '林晓', 'FEMALE', '1996-08-21', '13800000002', 'lin@talent.local', 2, 'PRODUCT_MANAGER', '2022-03-15', 'ACTIVE', 16000.00),
  (3, 'EMP0003', '周岚', 'FEMALE', '1998-01-09', '13800000003', 'zhou@talent.local', 1, 'TESTER', '2023-06-01', 'ACTIVE', 12000.00),
  (4, 'EMP0004', '许安', 'MALE', '1992-11-30', '13800000004', 'xu@talent.local', 3, 'ADMIN_STAFF', '2020-09-01', 'ACTIVE', 9000.00)
ON DUPLICATE KEY UPDATE name = VALUES(name);

UPDATE department SET manager_employee_id = 1 WHERE id = 1;
UPDATE department SET manager_employee_id = 2 WHERE id = 2;

INSERT INTO sys_user (id, username, password_hash, display_name, role, employee_id)
VALUES
  (1, 'admin', '$2b$12$1LqaqMhJtydEpFbATBNo0.304Nn5rBhJFhe6jGb3GAkHmC8smEh4G', '系统管理员', 'ADMIN', NULL),
  (2, 'hr', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', 'HR 林晓', 'HR', NULL),
  (3, 'manager', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '研发经理 陈默', 'MANAGER', 1),
  (4, 'employee', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '测试 周岚', 'EMPLOYEE', 3)
ON DUPLICATE KEY UPDATE username = VALUES(username);

INSERT INTO performance (employee_id, month, score, grade, reviewer_user_id, comment)
VALUES
  (1, DATE_FORMAT(CURDATE(), '%Y-%m'), 92.00, 'S', 2, '核心模块交付稳定'),
  (2, DATE_FORMAT(CURDATE(), '%Y-%m'), 85.00, 'A', 2, '需求梳理清晰'),
  (3, DATE_FORMAT(CURDATE(), '%Y-%m'), 76.00, 'B', 1, '测试覆盖提升'),
  (4, DATE_FORMAT(CURDATE(), '%Y-%m'), 88.00, 'A', 2, '行政支持及时')
ON DUPLICATE KEY UPDATE score = VALUES(score);
