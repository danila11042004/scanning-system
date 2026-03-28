-- Создание базы данных (выполнить отдельно)
-- CREATE DATABASE scanning_system;

-- 1. Сканеры
CREATE TABLE IF NOT EXISTS scanners (
                                        id BIGSERIAL PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45),
    scanner_type VARCHAR(50) NOT NULL,
    version VARCHAR(50),
    status VARCHAR(20) DEFAULT 'OFFLINE',
    last_heartbeat TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 2. Цели сканирования
CREATE TABLE IF NOT EXISTS targets (
                                       id BIGSERIAL PRIMARY KEY,
                                       url VARCHAR(512) NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    description TEXT,
    access_level VARCHAR(20) DEFAULT 'PUBLIC',
    auth_login VARCHAR(255),
    auth_password VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_scan_at TIMESTAMP
    );

-- 3. Паттерны поиска
CREATE TABLE IF NOT EXISTS patterns (
                                        id BIGSERIAL PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL,
    pattern_type VARCHAR(20) NOT NULL,
    pattern_value TEXT NOT NULL,
    category VARCHAR(100),
    severity VARCHAR(20) DEFAULT 'MEDIUM',
    is_active BOOLEAN DEFAULT TRUE,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 4. Хранилища
CREATE TABLE IF NOT EXISTS storage_locations (
                                                 id BIGSERIAL PRIMARY KEY,
                                                 name VARCHAR(255) NOT NULL,
    path VARCHAR(512) NOT NULL,
    storage_type VARCHAR(20) DEFAULT 'LOCAL',
    total_space_bytes BIGINT,
    used_space_bytes BIGINT DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 5. Инциденты
CREATE TABLE IF NOT EXISTS incidents (
                                         id BIGSERIAL PRIMARY KEY,
                                         incident_number VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'NEW',
    discovered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    analyst VARCHAR(100),
    resolution_notes TEXT
    );

-- 6. Связующая таблица: сканеры и цели
CREATE TABLE IF NOT EXISTS scanner_targets (
                                               scanner_id BIGINT NOT NULL,
                                               target_id BIGINT NOT NULL,
                                               assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                               PRIMARY KEY (scanner_id, target_id),
    FOREIGN KEY (scanner_id) REFERENCES scanners(id) ON DELETE CASCADE,
    FOREIGN KEY (target_id) REFERENCES targets(id) ON DELETE CASCADE
    );

-- 7. Связующая таблица: цели и паттерны
CREATE TABLE IF NOT EXISTS target_patterns (
                                               target_id BIGINT NOT NULL,
                                               pattern_id BIGINT NOT NULL,
                                               priority INT DEFAULT 5,
                                               PRIMARY KEY (target_id, pattern_id),
    FOREIGN KEY (target_id) REFERENCES targets(id) ON DELETE CASCADE,
    FOREIGN KEY (pattern_id) REFERENCES patterns(id) ON DELETE CASCADE
    );

-- 8. Найденные ресурсы
CREATE TABLE IF NOT EXISTS discovered_resources (
                                                    id BIGSERIAL PRIMARY KEY,
                                                    storage_id BIGINT NOT NULL,
                                                    scanner_id BIGINT NOT NULL,
                                                    target_id BIGINT NOT NULL,
                                                    original_url VARCHAR(1024),
    local_path VARCHAR(512) NOT NULL,
    file_name VARCHAR(255),
    file_size_bytes BIGINT,
    file_hash VARCHAR(64),
    mime_type VARCHAR(100),
    discovered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (storage_id) REFERENCES storage_locations(id),
    FOREIGN KEY (scanner_id) REFERENCES scanners(id),
    FOREIGN KEY (target_id) REFERENCES targets(id)
    );

-- 9. Обнаруженные совпадения
CREATE TABLE IF NOT EXISTS detected_matches (
                                                id BIGSERIAL PRIMARY KEY,
                                                resource_id BIGINT NOT NULL,
                                                pattern_id BIGINT NOT NULL,
                                                incident_id BIGINT,
                                                match_context TEXT,
                                                detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                FOREIGN KEY (resource_id) REFERENCES discovered_resources(id) ON DELETE CASCADE,
    FOREIGN KEY (pattern_id) REFERENCES patterns(id),
    FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE SET NULL
    );

-- 10. Пользователи
CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
-- Таблица задач сканирования
CREATE TABLE IF NOT EXISTS scan_tasks (
                                          id BIGSERIAL PRIMARY KEY,
                                          scanner_id BIGINT REFERENCES scanners(id),
    target_id BIGINT REFERENCES targets(id),
    pattern_id BIGINT REFERENCES patterns(id),
    start_url VARCHAR(1024) NOT NULL,
    depth INT DEFAULT 3,
    status VARCHAR(20) DEFAULT 'PENDING',
    pages_scanned INT DEFAULT 0,
    pages_with_matches INT DEFAULT 0,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT
    );

-- Таблица найденных страниц
CREATE TABLE IF NOT EXISTS discovered_pages (
                                                id BIGSERIAL PRIMARY KEY,
                                                scan_task_id BIGINT REFERENCES scan_tasks(id) ON DELETE CASCADE,
    storage_id BIGINT REFERENCES storage_locations(id),
    url VARCHAR(1024) NOT NULL,
    depth INT,
    title TEXT,
    has_keyword BOOLEAN DEFAULT FALSE,
    local_path VARCHAR(512),
    response_code INT,
    content_type VARCHAR(100),
    content_length BIGINT,
    discovered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Индексы для скорости
CREATE INDEX idx_scan_tasks_status ON scan_tasks(status);
CREATE INDEX idx_discovered_pages_task ON discovered_pages(scan_task_id);
CREATE INDEX idx_discovered_pages_keyword ON discovered_pages(has_keyword);
-- Вставляем тестового пользователя (пароль: admin123)
-- BCrypt хеш для "admin123"
INSERT INTO users (username, password, email, role)
VALUES ('admin', '$2a$10$Nk8gY8VqkY8VqkY8VqkY8OqkY8VqkY8VqkY8VqkY8VqkY8VqkY8Vqk', 'admin@example.com', 'ADMIN');

-- Вставляем тестовые данные
INSERT INTO scanners (name, ip_address, scanner_type, version, status) VALUES
                                                                           ('Main HTTP Scanner', '192.168.1.101', 'HTTP', '1.0.0', 'ONLINE'),
                                                                           ('Tor Scanner', '10.0.0.102', 'TOR', '1.0.0', 'OFFLINE'),
                                                                           ('Telegram Scanner', '192.168.1.103', 'TELEGRAM', '1.0.0', 'ONLINE');

INSERT INTO targets (url, target_type, description, access_level) VALUES
                                                                      ('https://example.com', 'HTTPS', 'Example website', 'PUBLIC'),
                                                                      ('ftp://files.example.com', 'FTP', 'FTP server', 'AUTH_REQUIRED'),
                                                                      ('https://forum.example', 'HTTPS', 'Forum with leaks', 'PUBLIC');

INSERT INTO patterns (name, pattern_type, pattern_value, category, severity) VALUES
                                                                                 ('Passport Number', 'REGEX', '\\b\\d{4}\\s\\d{6}\\b', 'PII', 'HIGH'),
                                                                                 ('Credit Card', 'REGEX', '\\b\\d{16}\\b', 'PCI', 'CRITICAL'),
                                                                                 ('Secret Keyword', 'KEYWORD', 'CONFIDENTIAL', 'CLASSIFICATION', 'HIGH');

INSERT INTO storage_locations (name, path, storage_type, total_space_bytes, is_primary, status) VALUES
                                                                                                    ('Primary Storage', '/data/scanner-storage/primary', 'LOCAL', 107374182400, TRUE, 'ACTIVE'),
                                                                                                    ('Archive Storage', '/data/scanner-storage/archive', 'LOCAL', 536870912000, FALSE, 'ACTIVE');