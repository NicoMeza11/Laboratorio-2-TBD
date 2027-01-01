package cl.alojamientos.backend.dto;

import java.math.BigDecimal;

public record PrecioSugeridoDTO(
        BigDecimal precioSugerido,
        long cantidadComparables
) {}