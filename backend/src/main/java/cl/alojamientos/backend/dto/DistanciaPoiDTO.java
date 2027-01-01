package cl.alojamientos.backend.dto;

import java.math.BigDecimal;

public record DistanciaPoiDTO(
        int puntoInteresId,
        String nombre,
        String categoria,
        BigDecimal distanciaMetros
) {}