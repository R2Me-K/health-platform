-- scripts/setup_pgr.sql
-- 用途：在已有表 public.roads 的前提下，创建 pgRouting 拓扑、计算 cost/reverse_cost，并提供测试查询
-- 说明：在执行前，请确认你已连接到目标数据库（例如：\c gisdb），并且表 public.roads 已存在且 geom 的 SRID = 4326
-- 运行示例： psql -d gisdb -U youruser -f scripts/setup_pgr.sql

-- 1) 确保扩展已启用
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgrouting;

-- 2) 确保表和列（如果缺失则创建/添加）
-- 请根据你的实际表结构调整列名
ALTER TABLE public.roads ADD COLUMN IF NOT EXISTS id SERIAL PRIMARY KEY;
ALTER TABLE public.roads ADD COLUMN IF NOT EXISTS cost DOUBLE PRECISION;
ALTER TABLE public.roads ADD COLUMN IF NOT EXISTS reverse_cost DOUBLE PRECISION;
ALTER TABLE public.roads ADD COLUMN IF NOT EXISTS maxspeed_num DOUBLE PRECISION;

-- 3) 检查 geom SRID（可选）
-- SELECT ST_SRID(geom) FROM public.roads LIMIT 1;
-- 如果不是 4326，请先投影或重新导入；下面假设 SRID=4326

-- 4) 创建拓扑（生成 roads_vertices_pgr 表并填 source/target）
-- 调整容忍度 tol（示例使用 0.00001）
SELECT pgr_createTopology('public.roads', 0.00001, 'geom', 'id');

-- 5) 提取 numeric maxspeed（如果 maxspeed 字段为字符串）
UPDATE public.roads
SET maxspeed_num = NULLIF(regexp_replace(COALESCE(maxspeed::text, ''), '[^0-9]', '', 'g'), '')::double precision;

-- 6) 为无 maxspeed 的记录填默认值（例如 30 km/h）
UPDATE public.roads
SET maxspeed_num = COALESCE(maxspeed_num, 30);

-- 7) 计算 cost（以秒为单位：cost = length_km / speed_kmh * 3600）
UPDATE public.roads
SET cost = (ST_Length(geom::geography) / 1000.0) / maxspeed_num * 3600.0;

-- 8) 计算 reverse_cost（若单行则设置为 -1 表示不可逆；否则与 cost 相同）
UPDATE public.roads
SET reverse_cost = CASE
    WHEN LOWER(COALESCE(oneway, '')) IN ('yes','true','1') THEN -1
    ELSE cost
END;

-- 可选：为调试查看少量数据
-- SELECT id, ST_Length(geom::geography) AS meters, maxspeed_num, cost, reverse_cost FROM public.roads LIMIT 10;

-- 9) 测试 pgr_dijkstra（把 START_LON/START_LAT/END_LON/END_LAT 替换为实际坐标）
-- 运行该查询来验证 geojson、总米数与总耗时（秒）
-- 示例：
-- WITH
-- start_vid AS (
--   SELECT id FROM public.roads_vertices_pgr
--   ORDER BY geom <-> ST_SetSRID(ST_MakePoint(START_LON, START_LAT), 4326) LIMIT 1
-- ),
-- end_vid AS (
--   SELECT id FROM public.roads_vertices_pgr
--   ORDER BY geom <-> ST_SetSRID(ST_MakePoint(END_LON, END_LAT), 4326) LIMIT 1
-- ),
-- route AS (
--   SELECT * FROM pgr_dijkstra(
--     'SELECT id, source, target, cost, reverse_cost FROM public.roads',
--     (SELECT id FROM start_vid),
--     (SELECT id FROM end_vid),
--     true
--   )
-- )
-- SELECT ST_AsGeoJSON(ST_LineMerge(ST_Collect(r.geom))) AS geojson,
--        SUM(ST_Length(r.geom::geography)) AS total_meters,
--        SUM(r.cost) AS total_cost_seconds
-- FROM route rt JOIN public.roads r ON r.id = rt.edge
-- WHERE rt.edge <> -1;

-- 10) 注意事项与调优建议
-- - 如果 pgr_createTopology 报错，请检查 geom 是否为 LINESTRING/MULTILINESTRING，并确认 SRID 正确
-- - 容忍度 tol 的设置影响节点合并；数据精度高时可以减小 tol
-- - cost 单位为秒；RouteService 中已假设 cost/total_cost_seconds 可直接转换为分钟


