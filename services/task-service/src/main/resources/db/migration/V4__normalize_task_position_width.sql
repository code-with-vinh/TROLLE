-- tasks.position duoc sap xep bang ORDER BY tren kieu chuoi, nhung phan base36 truoc day
-- duoc sinh voi do dai thay doi. Hau qua: "0|1jk:" (2000) < "0|rs:" (1000) theo thu tu chuoi,
-- khien danh sach hien sai thu tu va ham lay max position tra ve nham gia tri - tu task thu ba
-- tro di trong mot cot se sinh ra position trung va vi pham uq_tasks_column_position_active.
--
-- Zero-pad phan base36 ve do dai co dinh 7 de thu tu chuoi trung voi thu tu so.
-- Phep bien doi giu nguyen gia tri so nen khong lam doi thu tu hien tai cua cac task.

UPDATE tasks
SET position = split_part(position, '|', 1)
               || '|'
               || lpad(rtrim(split_part(position, '|', 2), ':'), 7, '0')
               || ':'
WHERE position ~ '^[0-2]\|[0-9a-z]+:$'
  AND length(rtrim(split_part(position, '|', 2), ':')) < 7;
