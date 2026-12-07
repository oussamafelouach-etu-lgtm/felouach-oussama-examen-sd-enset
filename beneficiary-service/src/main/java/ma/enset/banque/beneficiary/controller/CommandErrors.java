package ma.enset.banque.beneficiary.controller;

import java.util.Map;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class CommandErrors {
    @ExceptionHandler({CommandExecutionException.class, IllegalArgumentException.class,
        IllegalStateException.class, AggregateNotFoundException.class})
    public ResponseEntity<Map<String, String>> handle(RuntimeException exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        int status = cause instanceof AggregateNotFoundException ? 404
            : cause instanceof IllegalStateException ? 409 : 400;
        String message = cause.getMessage();
        return ResponseEntity.status(status).body(Map.of("message", message == null ? "Commande refusée." : message));
    }
}
