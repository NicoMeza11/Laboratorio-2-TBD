package cl.alojamientos.backend.controller;

import cl.alojamientos.backend.dto.DistanciaPoiDTO;
import cl.alojamientos.backend.service.DistanciaPoiService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alojamientos")
public class DistanciaPoiController {

    private final DistanciaPoiService service;

    public DistanciaPoiController(DistanciaPoiService service) {
        this.service = service;
    }

    @GetMapping("/{id}/puntos-interes")
    public List<DistanciaPoiDTO> obtenerDistancias(
            @PathVariable("id") int id) {

        return service.obtenerDistancias(id);
    }

    @PostMapping("/{id}/puntos-interes/actualizar")
    @PreAuthorize("hasRole('ANFITRION')")
    public List<DistanciaPoiDTO> actualizarDistancias(
            @PathVariable("id") int id,
            Authentication auth) {

        Long anfitrionId = (Long) auth.getDetails();

        return service.actualizarDistancias(id, anfitrionId);
    }
}