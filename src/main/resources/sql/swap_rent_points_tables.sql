ALTER TABLE rent_points RENAME TO rent_points_old;
ALTER TABLE rent_points_tmp RENAME TO rent_points;
ALTER TABLE rent_points_old RENAME TO rent_points_tmp;
TRUNCATE rent_points_tmp;