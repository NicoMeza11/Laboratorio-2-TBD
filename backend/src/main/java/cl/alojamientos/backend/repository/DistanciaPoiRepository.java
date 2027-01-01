package cl.alojamientos.backend.repository;

import cl.alojamientos.backend.dto.DistanciaPoiDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DistanciaPoiRepository {

    private final JdbcTemplate jdbcTemplate;

    public DistanciaPoiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<DistanciaPoiDTO> obtenerDistancias(int alojamientoId) {
        String sql = """
            SELECT p.id, p.nombre, d.categoria,
                   d.distancia_metros
            FROM public.alojamiento_distancia_poi d
            JOIN public.punto_interes p
                ON p.id = d.punto_interes_id
            WHERE d.alojamiento_id = ?
            ORDER BY d.distancia_metros
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new DistanciaPoiDTO(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getBigDecimal("distancia_metros")
                ),
                alojamientoId
        );
    }

    public void actualizarDistancias(int alojamientoId) {
        jdbcTemplate.update(
                "CALL public.sp_actualizar_distancias_poi(?)",
                alojamientoId
        );
    }

    public boolean estaPublicado(int alojamientoId) {
        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM public.alojamiento
                WHERE id = ?
                  AND estado_publicacion = 'PUBLICADO'
            )
            """;

        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(
                        sql, Boolean.class, alojamientoId
                )
        );
    }

    public boolean bloquearAlojamientoPropio(
            int alojamientoId, Long anfitrionId) {

        String sql = """
            SELECT id
            FROM public.alojamiento
            WHERE id = ?
              AND anfitrion_id = ?
            FOR UPDATE
            """;

        return !jdbcTemplate.queryForList(
                sql, Integer.class, alojamientoId, anfitrionId
        ).isEmpty();
    }
}