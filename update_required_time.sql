-- 为现有数据随机设置需求时间（发布日期后 5-30 天）
-- 在 H2 Console 中执行此脚本
-- URL: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:file:./data/testdb
-- Username: sa
-- Password: (留空)

-- 方法1：使用 DATEADD 和 RAND() 函数
-- 为每条记录设置一个随机的需求时间（发布时间 + 5到30天 + 随机小时）

UPDATE SERVICE_REQUESTS
SET REQUIRED_TIME = DATEADD('DAY', 
    5 + CAST(RAND() * 25 AS INT),  -- 随机 5-30 天
    DATEADD('HOUR', 
        CAST(RAND() * 12 AS INT) + 8,  -- 随机 8-20 点
        CREATE_TIME
    )
)
WHERE REQUIRED_TIME IS NULL;

-- 验证更新结果
SELECT 
    ID,
    TITLE,
    CREATE_TIME,
    REQUIRED_TIME,
    DATEDIFF('DAY', CREATE_TIME, REQUIRED_TIME) AS DAYS_AFTER
FROM SERVICE_REQUESTS
ORDER BY CREATE_TIME DESC
LIMIT 20;

-- 查看统计信息
SELECT 
    COUNT(*) AS TOTAL_RECORDS,
    COUNT(REQUIRED_TIME) AS HAS_REQUIRED_TIME,
    COUNT(*) - COUNT(REQUIRED_TIME) AS NO_REQUIRED_TIME
FROM SERVICE_REQUESTS;
