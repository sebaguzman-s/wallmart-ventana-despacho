-- ZONAS
CREATE TABLE zones (
  id VARCHAR(50) PRIMARY KEY,
  name VARCHAR(100) NOT NULL
);

-- VENTANAS DE DESPACHO
CREATE TABLE delivery_windows (
  id VARCHAR(80) PRIMARY KEY,
  delivery_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  capacity_total INT NOT NULL,
  price INT NOT NULL
);

-- CUPO POR ZONA EN CADA VENTANA
CREATE TABLE delivery_window_capacity_by_zone (
  delivery_window_id VARCHAR(80) NOT NULL,
  zone_id VARCHAR(50) NOT NULL,
  capacity INT NOT NULL,
  PRIMARY KEY (delivery_window_id, zone_id),
  CONSTRAINT fk_dw FOREIGN KEY (delivery_window_id) REFERENCES delivery_windows(id),
  CONSTRAINT fk_zone FOREIGN KEY (zone_id) REFERENCES zones(id)
);

-- Datos base de zonas
INSERT INTO zones (id, name) VALUES
  ('zone-1', 'Zona 1'),
  ('zone-2', 'Zona 2'),
  ('zone-3', 'Zona 3');

-- Genera ventanas para los próximos 7 días (4 bloques por día)
WITH RECURSIVE days(d) AS (
  SELECT 0
  UNION ALL
  SELECT d + 1 FROM days WHERE d < 6
),
slots(slot, start_time, end_time) AS (
  SELECT 1, TIME '09:00:00', TIME '11:00:00'
  UNION ALL SELECT 2, TIME '11:00:00', TIME '13:00:00'
  UNION ALL SELECT 3, TIME '15:00:00', TIME '17:00:00'
  UNION ALL SELECT 4, TIME '17:00:00', TIME '19:00:00'
)
INSERT INTO delivery_windows (id, delivery_date, start_time, end_time, capacity_total, price)
SELECT
  'w-' || FORMATDATETIME(CAST(DATEADD('DAY', d, CURRENT_DATE) AS TIMESTAMP), 'yyyyMMdd') || '-' || slot,
  DATEADD('DAY', d, CURRENT_DATE),
  start_time,
  end_time,
  10,
  2990
FROM days
CROSS JOIN slots;

-- Para cada ventana, asigna cupo por zona (suma = capacity_total = 10)
INSERT INTO delivery_window_capacity_by_zone (delivery_window_id, zone_id, capacity)
SELECT w.id, z.zone_id, z.capacity
FROM delivery_windows w
CROSS JOIN (VALUES
  ('zone-1', 6),
  ('zone-2', 2),
  ('zone-3', 2)
) z(zone_id, capacity);
