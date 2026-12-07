package ma.enset.banque.beneficiary.controller;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;
import java.util.List;
import java.util.Map;
import ma.enset.banque.beneficiary.entity.BeneficiaryView;
import ma.enset.banque.beneficiary.service.BeneficiaryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {
    private final BeneficiaryService service;

    public BeneficiaryController(BeneficiaryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(ACCEPTED)
    public Map<String, UUID> create(@Valid @RequestBody CreateBeneficiaryRequest request) {
        return Map.of("id", service.create(request));
    }

    @GetMapping
    public List<BeneficiaryView> list() { return service.list(); }

    @GetMapping("/{id}")
    public BeneficiaryView get(@PathVariable UUID id) { return service.get(id); }
}
