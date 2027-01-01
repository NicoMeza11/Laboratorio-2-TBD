package cl.alojamientos.backend.service;

import cl.alojamientos.backend.repository.PresionTuristicaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Service
public class PresionTuristicaService {

    private final PresionTuristicaRepository repository;

    public PresionTuristicaService(
            PresionTuristicaRepository repository) {
        this.repository = repository;
    }

    public String obtenerPresionTuristica(String mes) {

        YearMonth periodo;

        try {
            periodo = mes == null
                    ? YearMonth.now()
                    : YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El mes debe tener formato AAAA-MM"
            );
        }

        return repository.obtenerPresionTuristica(
                periodo.atDay(1)
        );
    }

    public void refrescar() {
        repository.refrescar();
    }
}