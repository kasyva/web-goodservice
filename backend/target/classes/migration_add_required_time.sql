-- 为现有的 service_requests 表添加 required_time 字段
-- 如果数据库已经存在，需要执行此迁移脚本

ALTER TABLE service_requests ADD COLUMN IF NOT EXISTS required_time TIMESTAMP;
