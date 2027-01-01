package cl.alojamientos.backend.controller;

import cl.alojamientos.backend.dto.PrecioSugeridoDTO;
import cl.alojamientos.backend.service.PrecioSugeridoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alojamientos")
public class PrecioSugeridoController {

    private final PrecioSugeridoService service;

    public PrecioSugeridoController(
            PrecioSugeridoService service) {
        this.service = service;
    }

    @GetMapping("/precio-sugerido")
    @PreAuthorize("hasRole('ANFITRION')")
    public PrecioSugeridoDTO obtenerPrecioSugerido(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng,
            @RequestParam("tipoId") int tipoId,
            @RequestParam("capacidad") int capacidad,
            @RequestParam(value = "alojamientoId",
                          required = false) Integer alojamientoId) {

        return service.obtenerPrecioSugerido(
                lat, lng, tipoId, capacidad, alojamientoId
        );
    }
}