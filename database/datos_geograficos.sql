-- Datos geográficos de prueba. Coordenadas aproximadas (longitud, latitud).
-- Los polígonos de barrios y la zona restringida son ficticios.
\connect alojamientos_db

UPDATE alojamiento a SET ubicacion = ST_SetSRID(ST_MakePoint(v.lng, v.lat), 4326)
FROM (VALUES
  (1, -70.6110, -33.4265), (2, -71.6270, -33.0430), (3, -71.5510, -33.0150),
  (4, -71.9750, -39.2760), (5, -72.9850, -41.3180), (6, -71.2700, -29.9100),
  (7, -68.2000, -22.9100), (8, -70.6230, -33.4480)
) AS v(id, lng, lat)
WHERE a.id = v.id;

INSERT INTO punto_interes (ciudad_id, categoria, nombre, geom)
SELECT c, cat, n, ST_SetSRID(ST_MakePoint(lng, lat), 4326)
FROM (VALUES
  (1,'METRO','Metro Pedro de Valdivia',-70.6130,-33.4255),
  (1,'MUSEO','Museo Nacional de Bellas Artes',-70.6436,-33.4356),
  (2,'MUSEO','Museo de Bellas Artes Palacio Baburizza',-71.6290,-33.0420),
  (3,'PLAYA','Playa Acapulco',-71.5530,-33.0120),
  (4,'PLAYA','Playa Grande de Pucón',-71.9790,-39.2720),
  (5,'PLAYA','Costanera de Puerto Varas',-72.9830,-41.3200),
  (6,'PLAYA','Avenida del Mar',-71.2850,-29.9200),
  (7,'MUSEO','Museo de San Pedro',-68.1990,-22.9095)
) AS v(c, cat, n, lng, lat);

INSERT INTO barrio (ciudad_id, nombre, geom)
SELECT c, n, ST_Multi(ST_MakeEnvelope(x - 0.015, y - 0.012, x + 0.015, y + 0.012, 4326))
FROM (VALUES
  (1,'Providencia',-70.6110,-33.4265), (1,'Barrio Italia',-70.6230,-33.4510),
  (2,'Cerro Alegre',-71.6270,-33.0430), (3,'Centro de Viña',-71.5510,-33.0150),
  (4,'Centro de Pucón',-71.9750,-39.2760), (5,'Centro de Puerto Varas',-72.9850,-41.3180),
  (6,'La Serena costa',-71.2700,-29.9100), (7,'Centro de San Pedro',-68.2000,-22.9100)
) AS v(c, n, x, y);

INSERT INTO zona_restriccion_turistica (ciudad_id, nombre, motivo, geom)
VALUES (1, 'Zona de prueba Santiago Centro', 'Ejemplo ficticio para la demostración',
        ST_Multi(ST_MakeEnvelope(-70.6550, -33.4420, -70.6460, -33.4340, 4326)));

DO $$
DECLARE r record;
BEGIN
  FOR r IN SELECT id FROM alojamiento LOOP
    CALL sp_actualizar_distancias_poi(r.id);
  END LOOP;
END $$;

CALL sp_refrescar_presion_turistica();
