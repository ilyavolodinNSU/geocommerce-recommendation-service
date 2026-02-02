ALTER TABLE retail_points RENAME TO retail_points_old;
ALTER TABLE retail_points_tmp RENAME TO retail_points;
ALTER TABLE retail_points_old RENAME TO retail_points_tmp;