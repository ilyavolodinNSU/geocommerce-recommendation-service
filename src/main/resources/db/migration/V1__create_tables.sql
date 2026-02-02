CREATE EXTENSION postgis;

CREATE TABLE buildings (
    id bigint PRIMARY KEY,
    geom geometry(Polygon,4326)
);

CREATE TABLE nodes (
    id bigint PRIMARY KEY,
    geom geometry(Point,4326)
);

CREATE TABLE rent_points (
    id bigint PRIMARY KEY,
    geom geometry(Point,4326),
    url text,
    square integer,
    price integer,
    recommend boolean
);

CREATE TABLE retail_points (
    id bigint PRIMARY KEY,
    name varchar(255),
    location geometry(Point,4326),
    category varchar(255) not null,
    building geometry(Polygon, 4326),
    isochrone geometry(Polygon, 4326)
);

CREATE TABLE rent_points_tmp (LIKE rent_points INCLUDING ALL);
CREATE TABLE retail_points_tmp (LIKE retail_points INCLUDING ALL);

CREATE INDEX idx_buildings_geom ON buildings USING GIST (geom);
CREATE INDEX idx_nodes_geom ON nodes USING GIST (geom);
CREATE INDEX idx_rent_points_geom ON rent_points USING GIST (geom);
CREATE INDEX idx_retail_points_location ON retail_points USING GIST (location);
CREATE INDEX idx_retail_points_building ON retail_points USING GIST (building);
CREATE INDEX idx_retail_points_isochrone ON retail_points USING GIST (isochrone);
