package ma.enset.banque.transfer.controller;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import java.util.List;
import java.util.Map;
import ma.enset.banque.transfer.entity.TransferView;
import ma.enset.banque.transfer.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(ACCEPTED)
    public Map<String, UUID> create(@Valid @RequestBody CreateTransferRequest request) {
        return Map.of("id", service.create(request));
    }

    @GetMapping
    public List<TransferView> list() { return service.list(); }

    @GetMapping("/{id}")
    public TransferView get(@PathVariable UUID id) { return service.get(id); }

    @PatchMapping("/{id}/status")
    @ResponseStatus(ACCEPTED)
    public void updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateTransferStatus request) {
        service.updateStatus(id, request);
    }
}
