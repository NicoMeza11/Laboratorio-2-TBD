package cl.alojamientos.backend.controller;

import cl.alojamientos.backend.dto.PuntoGeoJsonDTO;
import cl.alojamientos.backend.service.UbicacionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/alojamientos")
public class UbicacionController {

    private final UbicacionService service;

    public UbicacionController(UbicacionService service) {
        this.service = service;
    }

    @GetMapping(value = "/cercanos", produces = MediaType.APPLICATION_JSON_VALUE)
    public String buscarCercanos(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam double radio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkin,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkout,
            @RequestParam(defaultValue = "1") int huespedes) {
        return service.buscarCercanos(lat, lng, radio, checkin, checkout, huespedes);
    }

    @PutMapping("/{id}/ubicacion")
    public ResponseEntity<Void> actualizarUbicacion(Authentication auth, @PathVariable Long id,
                                                    @RequestBody PuntoGeoJsonDTO punto) {
        service.actualizarUbicacion(id, (Long) auth.getDetails(), punto);
        return ResponseEntity.noContent().build();
    }
}