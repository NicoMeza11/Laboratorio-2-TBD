package cl.alojamientos.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public class PresionTuristicaRepository {

    private final JdbcTemplate jdbcTemplate;

    public PresionTuristicaRepository(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String obtenerPresionTuristica(LocalDate mes) {

        String sql = """
            SELECT json_build_object(
                'type', 'FeatureCollection',
                'features', COALESCE(
                    json_agg(
                        json_build_object(
                            'type', 'Feature',
                            'geometry', public.ST_AsGeoJSON(geom)::json,
                            'properties', json_build_object(
                                'mes', mes,
                                'barrioId', barrio_id,
                                'barrio', barrio,
                                'ciudadId', ciudad_id,
                                'ciudad', ciudad,
                                'alojamientosActivos', alojamientos_activos,
                                'nochesOcupadas', noches_ocupadas,
                                'nochesDisponibles', noches_disponibles,
                                'porcentajeOcupacion', porcentaje_ocupacion
                            )
                        ) ORDER BY barrio_id
                    ), '[]'::json
                )
            )::text
            FROM public.mv_presion_turistica_barrio
            WHERE mes = ?
            """;

        return jdbcTemplate.queryForObject(
                sql, String.class, mes
        );
    }

    public void refrescar() {
        jdbcTemplate.execute(
                "CALL public.sp_refrescar_presion_turistica()"
        );
    }
}