CREATE TABLE IF NOT EXISTS map (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider VARCHAR(255),
    zoom INT
);

CREATE TABLE IF NOT EXISTS tour (
    tour_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    city_id BIGINT,
    tour_name VARCHAR(255),
    general_desc TEXT,
    price DOUBLE,
    is_active BOOLEAN DEFAULT TRUE
);

SET @dbname = DATABASE();
SET @tablename = "tour";
SET @columnname = "map_id";
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  "SELECT 1",
  "ALTER TABLE tour ADD COLUMN map_id BIGINT;"
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

CREATE TABLE IF NOT EXISTS poi (
    poi_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    city_id BIGINT,
    poi_name VARCHAR(255),
    poi_desc TEXT,
    description TEXT,
    poi_type VARCHAR(255),
    map_id BIGINT,
    category_id BIGINT,
    lat DOUBLE DEFAULT 0.0,
    lng DOUBLE DEFAULT 0.0
);

CREATE TABLE IF NOT EXISTS purchase (
    purchase_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tour_id BIGINT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchase_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_purchase_tour FOREIGN KEY (tour_id) REFERENCES tour(tour_id)
);

CREATE TABLE IF NOT EXISTS tour_poi (
    tour_id BIGINT NOT NULL,
    poi_id BIGINT NOT NULL,
    order_index INT NOT NULL,
    PRIMARY KEY (tour_id, poi_id),
    CONSTRAINT fk_tour_poi_tour FOREIGN KEY (tour_id) REFERENCES tour(tour_id),
    CONSTRAINT fk_tour_poi_poi FOREIGN KEY (poi_id) REFERENCES poi(poi_id)
);
