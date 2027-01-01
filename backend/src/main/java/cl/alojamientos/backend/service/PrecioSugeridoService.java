package cl.alojamientos.backend.service;

import cl.alojamientos.backend.dto.PrecioSugeridoDTO;
import cl.alojamientos.backend.repository.PrecioSugeridoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PrecioSugeridoService {

    private final PrecioSugeridoRepository repository;

    public PrecioSugeridoService(
            PrecioSugeridoRepository repository) {
        this.repository = repository;
    }

    public PrecioSugeridoDTO obtenerPrecioSugerido(
            double lat, double lng,
            int tipoId, int capacidad,
            Integer alojamientoId) {

        if (!(lng >= -180 && lng <= 180
                && lat >= -90 && lat <= 90)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Coordenadas fuera de rango"
            );
        }

        if (tipoId < 1 || capacidad < 1
                || (alojamientoId != null && alojamientoId < 1)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Parametros invalidos"
            );
        }

        return repository.obtenerPrecioSugerido(
                lat, lng, tipoId, capacidad, alojamientoId
        );
    }
}