package cl.alojamientos.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class PuntoGeoJsonDTO {
    private String type;
    private List<Double> coordinates;
}