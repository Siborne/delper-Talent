SET NAMES utf8mb4;
USE hrms;

-- Mock dataset for demos and screenshots.
-- This script replaces all business rows. Run it only against a demo database.

DELETE FROM salary_record;
DELETE FROM performance;
DELETE FROM sys_user;
DELETE FROM employee;
DELETE FROM department;

ALTER TABLE department AUTO_INCREMENT = 1;
ALTER TABLE employee AUTO_INCREMENT = 1;
ALTER TABLE sys_user AUTO_INCREMENT = 1;
ALTER TABLE performance AUTO_INCREMENT = 1;
ALTER TABLE salary_record AUTO_INCREMENT = 1;

INSERT INTO department (id, name, manager_employee_id, description, allow_manager_salary_view) VALUES
  (1, '研发部', 1, '负责核心产品研发与交付', TRUE),
  (2, '产品部', 6, '负责产品规划、需求与版本节奏', FALSE),
  (3, '测试部', 10, '负责质量保障、自动化与回归', FALSE),
  (4, '行政部', 12, '负责办公环境、行政支持与员工服务', FALSE),
  (5, '财务部', 15, '负责预算、报销与薪酬发放', FALSE),
  (6, '市场部', 27, '负责品牌、活动与渠道合作', FALSE);

INSERT INTO employee (id, emp_no, name, gender, birth_date, phone, email, department_id, position_type, hire_date, status, base_salary) VALUES
  (1, 'EMP0001', '陈默', 'MALE', '1994-03-12', '13800000001', 'chen@hrms.local', 1, 'DEVELOPER', '2021-07-01', 'ACTIVE', 18000.00),
  (2, 'EMP0002', '周岚', 'FEMALE', '1998-01-09', '13800000002', 'zhou@hrms.local', 3, 'TESTER', '2023-06-01', 'ACTIVE', 12000.00),
  (3, 'EMP0003', '李想', 'MALE', '1993-05-18', '13800000003', 'li@hrms.local', 1, 'DEVELOPER', '2020-09-14', 'ACTIVE', 22000.00),
  (4, 'EMP0004', '王珂', 'FEMALE', '1996-11-02', '13800000004', 'wang@hrms.local', 1, 'DEVELOPER', '2022-02-21', 'ACTIVE', 16000.00),
  (5, 'EMP0005', '赵磊', 'MALE', '1995-07-27', '13800000005', 'zhao@hrms.local', 1, 'DEVELOPER', '2021-11-08', 'ACTIVE', 14000.00),
  (6, 'EMP0006', '林晓', 'FEMALE', '1996-08-21', '13800000006', 'lin@hrms.local', 2, 'PRODUCT_MANAGER', '2022-03-15', 'ACTIVE', 16000.00),
  (7, 'EMP0007', '孙悦', 'FEMALE', '1992-04-06', '13800000007', 'sun@hrms.local', 2, 'PRODUCT_MANAGER', '2019-05-20', 'ACTIVE', 20000.00),
  (8, 'EMP0008', '何川', 'MALE', '1997-10-13', '13800000008', 'he@hrms.local', 1, 'DEVELOPER', '2023-01-09', 'ACTIVE', 20000.00),
  (9, 'EMP0009', '郑楠', 'FEMALE', '1999-02-25', '13800000009', 'zheng@hrms.local', 2, 'PRODUCT_MANAGER', '2024-04-01', 'ACTIVE', 13000.00),
  (10, 'EMP0010', '许安', 'MALE', '1992-11-30', '13800000010', 'xu@hrms.local', 3, 'TESTER', '2020-09-01', 'ACTIVE', 11000.00),
  (11, 'EMP0011', '高远', 'MALE', '1996-06-15', '13800000011', 'gao@hrms.local', 3, 'TESTER', '2022-08-15', 'ACTIVE', 13500.00),
  (12, 'EMP0012', '苏晴', 'FEMALE', '1994-12-03', '13800000012', 'su@hrms.local', 4, 'ADMIN_STAFF', '2021-03-01', 'ACTIVE', 9000.00),
  (13, 'EMP0013', '罗佳', 'FEMALE', '1998-09-19', '13800000013', 'luo@hrms.local', 4, 'ADMIN_STAFF', '2023-07-10', 'ACTIVE', 8500.00),
  (14, 'EMP0014', '唐宁', 'MALE', '1995-01-22', '13800000014', 'tang@hrms.local', 4, 'ADMIN_STAFF', '2022-05-05', 'ACTIVE', 9500.00),
  (15, 'EMP0015', '魏然', 'MALE', '1991-08-08', '13800000015', 'wei@hrms.local', 5, 'ADMIN_STAFF', '2018-10-08', 'ACTIVE', 11000.00),
  (16, 'EMP0016', '蒋雯', 'FEMALE', '1997-03-30', '13800000016', 'jiang@hrms.local', 5, 'ADMIN_STAFF', '2023-02-13', 'ACTIVE', 10500.00),
  (17, 'EMP0017', '郭航', 'MALE', '1996-05-11', '13800000017', 'guo@hrms.local', 1, 'DEVELOPER', '2022-06-20', 'ACTIVE', 17000.00),
  (18, 'EMP0018', '沈墨', 'MALE', '1993-09-02', '13800000018', 'shen@hrms.local', 1, 'DEVELOPER', '2020-12-01', 'ACTIVE', 19000.00),
  (19, 'EMP0019', '韩雪', 'FEMALE', '1999-07-07', '13800000019', 'han@hrms.local', 1, 'DEVELOPER', '2024-03-18', 'ACTIVE', 15000.00),
  (20, 'EMP0020', '秦朗', 'MALE', '1994-10-26', '13800000020', 'qin@hrms.local', 2, 'PRODUCT_MANAGER', '2021-09-06', 'ACTIVE', 18000.00),
  (21, 'EMP0021', '叶青', 'FEMALE', '1998-04-17', '13800000021', 'ye@hrms.local', 2, 'PRODUCT_MANAGER', '2023-11-20', 'ACTIVE', 15000.00),
  (22, 'EMP0022', '邓超', 'MALE', '1995-12-12', '13800000022', 'deng@hrms.local', 3, 'TESTER', '2022-01-10', 'ACTIVE', 12500.00),
  (23, 'EMP0023', '曹颖', 'FEMALE', '1999-06-23', '13800000023', 'cao@hrms.local', 3, 'TESTER', '2024-05-06', 'ACTIVE', 11500.00),
  (24, 'EMP0024', '彭博', 'MALE', '1993-02-14', '13800000024', 'peng@hrms.local', 4, 'ADMIN_STAFF', '2020-08-17', 'ACTIVE', 8800.00),
  (25, 'EMP0025', '董洁', 'FEMALE', '1996-12-29', '13800000025', 'dong@hrms.local', 4, 'ADMIN_STAFF', '2022-10-24', 'ACTIVE', 9200.00),
  (26, 'EMP0026', '袁野', 'MALE', '1992-07-04', '13800000026', 'yuan@hrms.local', 5, 'ADMIN_STAFF', '2019-04-15', 'ACTIVE', 10800.00),
  (27, 'EMP0027', '方宁', 'FEMALE', '1997-01-16', '13800000027', 'fang@hrms.local', 6, 'PRODUCT_MANAGER', '2022-12-05', 'ACTIVE', 14500.00),
  (28, 'EMP0028', '石磊', 'MALE', '1995-03-08', '13800000028', 'shi@hrms.local', 6, 'PRODUCT_MANAGER', '2021-06-21', 'ACTIVE', 15500.00),
  (29, 'EMP0029', '卢娜', 'FEMALE', '1998-08-31', '13800000029', 'lu@hrms.local', 6, 'PRODUCT_MANAGER', '2023-09-11', 'ACTIVE', 13500.00),
  (30, 'EMP0030', '贺军', 'MALE', '1994-11-11', '13800000030', 'hejun@hrms.local', 4, 'ADMIN_STAFF', '2021-12-13', 'RESIGNED', 8600.00),
  (31, 'EMP0031', '方舟', 'FEMALE', '1993-06-02', '13800000031', 'fangzhou@hrms.local', 4, 'ADMIN_STAFF', '2020-04-20', 'ACTIVE', 12000.00);

INSERT INTO sys_user (id, username, password_hash, display_name, role, employee_id) VALUES
  (1, 'admin', '$2b$12$1LqaqMhJtydEpFbATBNo0.304Nn5rBhJFhe6jGb3GAkHmC8smEh4G', '系统管理员 方舟', 'ADMIN', 31),
  (2, 'hr', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', 'HR 苏晴', 'HR', 12),
  (3, 'manager', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '研发经理 陈默', 'MANAGER', 1),
  (4, 'employee', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '测试 周岚', 'EMPLOYEE', 2),
  (5, 'manager_product', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '产品经理 林晓', 'MANAGER', 6),
  (6, 'manager_test', '$2b$12$V3F4rkrUuOLIHic0qhB.C.dwflPwhDVTGWNaeOUE.bOBe2fIF58ca', '测试经理 许安', 'MANAGER', 10);

INSERT INTO performance (employee_id, month, score, grade, reviewer_user_id, comment)
SELECT t.employee_id,
       t.month,
       t.score,
       CASE
         WHEN t.score >= 90 THEN 'S'
         WHEN t.score >= 80 THEN 'A'
         WHEN t.score >= 70 THEN 'B'
         WHEN t.score >= 60 THEN 'C'
         ELSE 'D'
       END,
       t.reviewer_user_id,
       CONCAT(t.label, '模拟绩效')
FROM (
  SELECT e.id AS employee_id,
         m.month,
         ROUND(62 + MOD(e.id * 7 + m.offset, 38), 2) AS score,
         CASE e.department_id
           WHEN 1 THEN 3
           WHEN 2 THEN 5
           WHEN 3 THEN 6
           ELSE 2
         END AS reviewer_user_id,
         m.label
  FROM employee e
  CROSS JOIN (
    SELECT DATE_FORMAT(CURDATE(), '%Y-%m') AS month, 0 AS offset, '本月' AS label
    UNION ALL
    SELECT DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH, '%Y-%m'), 1, '上月'
    UNION ALL
    SELECT DATE_FORMAT(CURDATE() - INTERVAL 2 MONTH, '%Y-%m'), 2, '前月'
  ) m
) t;
