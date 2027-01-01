package cl.alojamientos.backend.repository;

import cl.alojamientos.backend.dto.PrecioSugeridoDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PrecioSugeridoRepository {

    private final JdbcTemplate jdbcTemplate;

    public PrecioSugeridoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PrecioSugeridoDTO obtenerPrecioSugerido(
            double lat, double lng,
            int tipoId, int capacidad,
            Integer alojamientoId) {

        String sql = """
            SELECT precio_sugerido, cantidad_comparables
            FROM public.fn_precio_sugerido(
                ?, ?, ?, ?, CAST(? AS INTEGER)
            )
            """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> new PrecioSugeridoDTO(
                        rs.getBigDecimal("precio_sugerido"),
                        rs.getLong("cantidad_comparables")
                ),
                lat, lng, tipoId, capacidad, alojamientoId
        );
    }
}