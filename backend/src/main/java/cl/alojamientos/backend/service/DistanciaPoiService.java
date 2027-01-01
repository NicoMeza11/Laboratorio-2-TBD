package cl.alojamientos.backend.service;

import cl.alojamientos.backend.dto.DistanciaPoiDTO;
import cl.alojamientos.backend.repository.DistanciaPoiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DistanciaPoiService {

    private final DistanciaPoiRepository repository;

    public DistanciaPoiService(DistanciaPoiRepository repository) {
        this.repository = repository;
    }

    public List<DistanciaPoiDTO> obtenerDistancias(int alojamientoId) {

        validarId(alojamientoId);

        if (!repository.estaPublicado(alojamientoId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Alojamiento no disponible"
            );
        }

        return repository.obtenerDistancias(alojamientoId);
    }

    @Transactional
    public List<DistanciaPoiDTO> actualizarDistancias(
            int alojamientoId, Long anfitrionId) {

        validarId(alojamientoId);

        if (!repository.bloquearAlojamientoPropio(
                alojamientoId, anfitrionId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tiene permisos sobre este alojamiento"
            );
        }

        repository.actualizarDistancias(alojamientoId);

        return repository.obtenerDistancias(alojamientoId);
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador invalido"
            );
        }
    }
}