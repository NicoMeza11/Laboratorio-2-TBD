package cl.alojamientos.backend.service;

import cl.alojamientos.backend.dto.PuntoGeoJsonDTO;
import cl.alojamientos.backend.repository.UbicacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class UbicacionService {

    private final UbicacionRepository repository;

    public UbicacionService(UbicacionRepository repository) {
        this.repository = repository;
    }

    public String buscarCercanos(double lat, double lng, double radio,
                                 LocalDate checkin, LocalDate checkout, int huespedes) {
        validarCoordenadas(lng, lat);
        if (!(radio > 0 && radio <= 50000)) {
            throw error("El radio debe estar entre 1 y 50000 metros");
        }
        if (!checkout.isAfter(checkin)) {
            throw error("El checkout debe ser posterior al checkin");
        }
        if (huespedes < 1) {
            throw error("Debe haber al menos un huésped");
        }
        return repository.buscarCercanos(lng, lat, radio, checkin, checkout, huespedes);
    }

    public void actualizarUbicacion(Long id, Long anfitrionId, PuntoGeoJsonDTO punto) {
        if (punto == null || !"Point".equals(punto.getType()) || punto.getCoordinates() == null
                || punto.getCoordinates().size() != 2
                || punto.getCoordinates().get(0) == null || punto.getCoordinates().get(1) == null) {
            throw error("Se espera un Point GeoJSON: [longitud, latitud]");
        }
        double lng = punto.getCoordinates().get(0);
        double lat = punto.getCoordinates().get(1);
        validarCoordenadas(lng, lat);
        if (repository.actualizarUbicacion(id, anfitrionId, lng, lat) == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Alojamiento no encontrado / No tiene permisos para editar");
        }
    }

    private void validarCoordenadas(double lng, double lat) {
        if (!(lng >= -180 && lng <= 180 && lat >= -90 && lat <= 90)) {
            throw error("Coordenadas fuera de rango");
        }
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}