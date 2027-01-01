package cl.alojamientos.backend;

import cl.alojamientos.backend.dto.*;
import cl.alojamientos.backend.repository.*;
import cl.alojamientos.backend.service.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FuncionalidadesEspacialesTest {

    @Test
    void consultarPrecioSugerido() {
        var repository = mock(PrecioSugeridoRepository.class);
        var service = new PrecioSugeridoService(repository);

        var esperado = new PrecioSugeridoDTO(
                new BigDecimal("45000.00"), 3
        );

        when(repository.obtenerPrecioSugerido(
                -33.45, -70.66, 1, 4, null
        )).thenReturn(esperado);

        assertEquals(esperado,
                service.obtenerPrecioSugerido(
                        -33.45, -70.66, 1, 4, null
                ));
    }

    @Test
    void rechazarCoordenadasInvalidas() {
        var repository = mock(PrecioSugeridoRepository.class);
        var service = new PrecioSugeridoService(repository);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.obtenerPrecioSugerido(
                        100, -70.66, 1, 4, null
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verifyNoInteractions(repository);
    }

    @Test
    void consultarPuntosDeInteres() {
        var repository = mock(DistanciaPoiRepository.class);
        var service = new DistanciaPoiService(repository);

        var puntos = List.of(
                new DistanciaPoiDTO(
                        1, "Metro", "METRO",
                        new BigDecimal("350.00")
                )
        );

        when(repository.estaPublicado(1)).thenReturn(true);
        when(repository.obtenerDistancias(1)).thenReturn(puntos);

        assertEquals(puntos, service.obtenerDistancias(1));
    }

    @Test
    void rechazarActualizacionDeAlojamientoAjeno() {
        var repository = mock(DistanciaPoiRepository.class);
        var service = new DistanciaPoiService(repository);

        when(repository.bloquearAlojamientoPropio(1, 5L))
                .thenReturn(false);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.actualizarDistancias(1, 5L)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());

        verify(repository, never()).actualizarDistancias(1);
    }

    @Test
    void actualizarDistanciasComoPropietario() {
        var repository = mock(DistanciaPoiRepository.class);
        var service = new DistanciaPoiService(repository);

        when(repository.bloquearAlojamientoPropio(1, 2L))
                .thenReturn(true);

        when(repository.obtenerDistancias(1))
                .thenReturn(List.of());

        service.actualizarDistancias(1, 2L);

        verify(repository).actualizarDistancias(1);
    }

    @Test
    void consultarPresionTuristica() {
        var repository = mock(PresionTuristicaRepository.class);
        var service = new PresionTuristicaService(repository);

        String geojson = """
            {"type":"FeatureCollection","features":[]}
            """;

        when(repository.obtenerPresionTuristica(
                LocalDate.of(2027, 1, 1)
        )).thenReturn(geojson);

        assertEquals(
                geojson,
                service.obtenerPresionTuristica("2027-01")
        );
    }

    @Test
    void rechazarMesInvalido() {
        var repository = mock(PresionTuristicaRepository.class);
        var service = new PresionTuristicaService(repository);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.obtenerPresionTuristica("2027-15")
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verifyNoInteractions(repository);
    }

    @Test
    void refrescarVistaMaterializada() {
        var repository = mock(PresionTuristicaRepository.class);
        var service = new PresionTuristicaService(repository);

        service.refrescar();

        verify(repository).refrescar();
    }
}