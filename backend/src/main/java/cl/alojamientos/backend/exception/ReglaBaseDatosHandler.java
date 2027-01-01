package cl.alojamientos.backend.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Map;

@RestControllerAdvice
public class ReglaBaseDatosHandler {

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> manejar(DataAccessException e) {
        if (e.getMostSpecificCause() instanceof SQLException sql && "P0001".equals(sql.getSQLState())) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", sql.getMessage()));
        }
        throw e;
    }
}