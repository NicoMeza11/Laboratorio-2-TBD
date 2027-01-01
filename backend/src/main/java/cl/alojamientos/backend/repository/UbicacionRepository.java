package cl.alojamientos.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public class UbicacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public UbicacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String buscarCercanos(double lng, double lat, double radio,
                                 LocalDate checkin, LocalDate checkout, int huespedes) {
        String sql = """
            WITH punto AS (
                SELECT ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography AS g
            ),
            resultado AS (
                SELECT a.id, a.titulo, a.tipo_id, a.capacidad_max, a.precio_base_noche, a.ubicacion,
                       ST_Distance(a.ubicacion::geography, p.g) AS distancia_m
                FROM alojamiento a CROSS JOIN punto p
                WHERE a.estado_publicacion = 'PUBLICADO'
                  AND a.capacidad_max >= ?
                  AND (?::date - ?::date) >= a.estadia_minima
                  AND ST_DWithin(a.ubicacion::geography, p.g, ?)
                  AND public.fn_alojamiento_disponible(a.id, ?::date, ?::date)
            )
            SELECT json_build_object(
                'type', 'FeatureCollection',
                'features', COALESCE(json_agg(json_build_object(
                    'type', 'Feature',
                    'geometry', ST_AsGeoJSON(ubicacion)::json,
                    'properties', json_build_object(
                        'id', id, 'titulo', titulo, 'tipoId', tipo_id,
                        'capacidadMax', capacidad_max, 'precioBaseNoche', precio_base_noche,
                        'distanciaM', round(distancia_m::numeric, 1))
                ) ORDER BY distancia_m), '[]'::json)
            )::text
            FROM resultado
            """;
        return jdbcTemplate.queryForObject(sql, String.class,
                lng, lat, huespedes, checkout, checkin, radio, checkin, checkout);
    }

    public int actualizarUbicacion(Long id, Long anfitrionId, double lng, double lat) {
        String sql = "UPDATE alojamiento SET ubicacion = ST_SetSRID(ST_MakePoint(?, ?), 4326) "
                + "WHERE id = ? AND anfitrion_id = ?";
        return jdbcTemplate.update(sql, lng, lat, id, anfitrionId);
    }
}
