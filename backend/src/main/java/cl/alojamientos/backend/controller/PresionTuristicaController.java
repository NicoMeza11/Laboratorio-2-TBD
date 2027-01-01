package cl.alojamientos.backend.controller;

import cl.alojamientos.backend.service.PresionTuristicaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/presion-turistica")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PresionTuristicaController {

    private final PresionTuristicaService service;

    public PresionTuristicaController(
            PresionTuristicaService service) {
        this.service = service;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public String obtenerPresionTuristica(
            @RequestParam(value = "mes", required = false)
            String mes) {

        return service.obtenerPresionTuristica(mes);
    }

    @PostMapping("/refrescar")
    public ResponseEntity<Void> refrescar() {
        service.refrescar();
        return ResponseEntity.noContent().build();
    }
}