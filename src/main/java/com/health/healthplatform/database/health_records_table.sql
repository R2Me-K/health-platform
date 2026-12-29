-- 健康记录表
CREATE TABLE IF NOT EXISTS health_records (
  record_id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL,
  record_date DATE NOT NULL,
  health_status VARCHAR(20),
  symptoms TEXT,
  temperature NUMERIC(4,1),
  notes TEXT,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

COMMENT ON TABLE health_records IS '个人健康记录表';
COMMENT ON COLUMN health_records.record_id IS '记录ID（自增主键）';
COMMENT ON COLUMN health_records.user_id IS '用户ID（外键关联users表）';
COMMENT ON COLUMN health_records.record_date IS '记录日期';
COMMENT ON COLUMN health_records.health_status IS '健康状态（良好/一般/不适）';
COMMENT ON COLUMN health_records.symptoms IS '症状描述';
COMMENT ON COLUMN health_records.temperature IS '体温';
COMMENT ON COLUMN health_records.notes IS '备注';
COMMENT ON COLUMN health_records.create_time IS '创建时间';

