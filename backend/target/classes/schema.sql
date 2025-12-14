-- 用户表
CREATE TABLE IF NOT EXISTS users
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50) UNIQUE NOT NULL,
    password      VARCHAR(100) NOT NULL,
    user_type     VARCHAR(20) NOT NULL DEFAULT '普通用户',
    real_name     VARCHAR(50),
    phone         VARCHAR(11),
    user_profile  TEXT,
    create_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 地域表
CREATE TABLE IF NOT EXISTS regions
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    region_code   VARCHAR(20) UNIQUE NOT NULL,
    region_name   VARCHAR(100) NOT NULL,
    city          VARCHAR(100),
    province      VARCHAR(100) NOT NULL
);

-- 服务类型编码表
CREATE TABLE IF NOT EXISTS service_types
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    type_code     VARCHAR(20) UNIQUE NOT NULL,
    type_name     VARCHAR(100) NOT NULL,
    description   VARCHAR(500)
);

-- 我需要服务需求表
CREATE TABLE IF NOT EXISTS service_requests
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL,
    region_id     INT,
    service_type  VARCHAR(100) NOT NULL,
    title         VARCHAR(200) NOT NULL,
    description   TEXT,
    required_time TIMESTAMP,
    image_files   TEXT,
    video_files   TEXT,
    status        INT DEFAULT 0,
    create_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (region_id) REFERENCES regions(id)
);

-- 我服务响应表
CREATE TABLE IF NOT EXISTS service_responses
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    request_id    INT NOT NULL,
    user_id       INT NOT NULL,
    description   TEXT,
    image_files   TEXT,
    video_files   TEXT,
    status        INT DEFAULT 0,
    create_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES service_requests(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 服务成功明细表
CREATE TABLE IF NOT EXISTS successful_services
(
    id               INT PRIMARY KEY AUTO_INCREMENT,
    request_id       INT NOT NULL,
    request_user_id  INT NOT NULL,
    response_id      INT NOT NULL,
    response_user_id INT NOT NULL,
    accept_date      DATE NOT NULL,
    CONSTRAINT uq_success UNIQUE (request_id, response_id),
    FOREIGN KEY (request_id) REFERENCES service_requests(id),
    FOREIGN KEY (request_user_id) REFERENCES users(id),
    FOREIGN KEY (response_id) REFERENCES service_responses(id),
    FOREIGN KEY (response_user_id) REFERENCES users(id)
);
