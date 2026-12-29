-- 用户行程表
CREATE TABLE IF NOT EXISTS user_itinerary (
  itinerary_id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL,
  location VARCHAR(255) NOT NULL,
  visit_date DATE NOT NULL,
  risk_level VARCHAR(20),
  risk_alert TEXT,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

COMMENT ON TABLE user_itinerary IS '用户行程记录表';
COMMENT ON COLUMN user_itinerary.itinerary_id IS '行程ID（自增主键）';
COMMENT ON COLUMN user_itinerary.user_id IS '用户ID（外键关联users表）';
COMMENT ON COLUMN user_itinerary.location IS '访问地点';
COMMENT ON COLUMN user_itinerary.visit_date IS '访问日期';
COMMENT ON COLUMN user_itinerary.risk_level IS '风险等级（高风险/中风险/低风险）';
COMMENT ON COLUMN user_itinerary.risk_alert IS '风险提醒信息';
COMMENT ON COLUMN user_itinerary.create_time IS '创建时间';

