INSERT OR IGNORE INTO user (username, password, nickname, avatar)
SELECT 'admin', 'admin123', 'Admin', NULL
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin');
