-- 先插入权限（无依赖）
INSERT INTO permissions (name, description, resource, action) VALUES ('user:create', '创建用户', '/api/users', 'POST');
INSERT INTO permissions (name, description, resource, action) VALUES ('user:read', '查看用户', '/api/users', 'GET');
INSERT INTO permissions (name, description, resource, action) VALUES ('user:update', '更新用户', '/api/users', 'PUT');
INSERT INTO permissions (name, description, resource, action) VALUES ('user:delete', '删除用户', '/api/users', 'DELETE');
INSERT INTO permissions (name, description, resource, action) VALUES ('role:create', '创建角色', '/api/roles', 'POST');
INSERT INTO permissions (name, description, resource, action) VALUES ('role:read', '查看角色', '/api/roles', 'GET');
INSERT INTO permissions (name, description, resource, action) VALUES ('role:update', '更新角色', '/api/roles', 'PUT');
INSERT INTO permissions (name, description, resource, action) VALUES ('role:delete', '删除角色', '/api/roles', 'DELETE');
INSERT INTO permissions (name, description, resource, action) VALUES ('system:config', '系统配置', '/api/system', 'CONFIG');
INSERT INTO permissions (name, description, resource, action) VALUES ('system:logs', '系统日志', '/api/system', 'LOGS');
INSERT INTO permissions (name, description, resource, action) VALUES ('system:monitor', '系统监控', '/api/system', 'MONITOR');
INSERT INTO permissions (name, description, resource, action) VALUES ('report:generate', '生成报表', '/api/reports', 'POST');
INSERT INTO permissions (name, description, resource, action) VALUES ('report:view', '查看报表', '/api/reports', 'GET');

-- 再插入角色（无依赖）
INSERT INTO roles (name, description) VALUES ('ROLE_ADMIN', '管理员角色，拥有所有权限');
INSERT INTO roles (name, description) VALUES ('ROLE_USER', '普通用户角色，拥有基本权限');
INSERT INTO roles (name, description) VALUES ('ROLE_GUEST', '访客角色，只有只读权限');

-- 再插入用户（无依赖）
INSERT INTO users (username, password, email, enabled) VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@swu.edu.cn', TRUE);
INSERT INTO users (username, password, email, enabled) VALUES ('user', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user@swu.edu.cn', TRUE);
INSERT INTO users (username, password, email, enabled) VALUES ('guest', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'guest@swu.edu.cn', TRUE);
INSERT INTO users (username, password, email, enabled) VALUES ('disabled', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'disabled@swu.edu.cn', FALSE);

-- 插入角色-权限关联（依赖 roles 和 permissions）
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 1);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 2);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 3);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 4);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 5);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 6);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 7);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 8);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 9);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 10);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 11);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 12);
INSERT INTO role_permission (role_id, permission_id) VALUES (1, 13);
INSERT INTO role_permission (role_id, permission_id) VALUES (2, 2);
INSERT INTO role_permission (role_id, permission_id) VALUES (3, 2);

-- 插入用户-角色关联（依赖 users 和 roles）
INSERT INTO user_role (user_id, role_id) VALUES (1, 1);
INSERT INTO user_role (user_id, role_id) VALUES (2, 2);
INSERT INTO user_role (user_id, role_id) VALUES (3, 3);
INSERT INTO user_role (user_id, role_id) VALUES (4, 2);


INSERT INTO coach_levels (name, points_threshold, commission_rate, benefits) VALUES
('青铜', 0,   20.00, '基础等级，平台抽成20%'),
('白银', 100, 15.00, '公益积分达100，平台抽成降至15%'),
('黄金', 300, 12.00, '公益积分达300，平台抽成降至12%，优先曝光'),
('钻石', 500, 10.00, '公益积分达500，平台抽成降至10%，首页推荐位');