-- 初始化角色数据
INSERT INTO roles (type, name, description, created_at) VALUES 
('SUPER_ADMIN', '超级管理员', '系统最高权限，拥有所有功能权限', CURRENT_TIMESTAMP),
('ADMIN', '管理员', '拥有审核、用户管理等权限', CURRENT_TIMESTAMP),
('USER', '普通用户', '可以提交漏洞、查看项目', CURRENT_TIMESTAMP);

-- 初始化测试用户（密码为 123456 的 BCrypt 哈希）
INSERT INTO users (username, email, password, nickname, role, enabled, created_at, updated_at) VALUES 
('admin', 'admin@vulnplanet.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '系统管理员', 'SUPER_ADMIN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('reviewer', 'reviewer@vulnplanet.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '审核员', 'ADMIN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('hunter', 'hunter@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '白帽子', 'USER', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
