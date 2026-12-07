package ma.enset.banque.beneficiary.service;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;
import java.util.List;
import ma.enset.banque.beneficiary.command.*;
import ma.enset.banque.beneficiary.entity.BeneficiaryView;
import ma.enset.banque.beneficiary.repository.BeneficiaryRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class BeneficiaryService {
    private final CommandGateway commands;
    private final BeneficiaryRepository repository;

    public BeneficiaryService(CommandGateway commands, BeneficiaryRepository repository) {
        this.commands = commands;
        this.repository = repository;
    }

    public UUID create(CreateBeneficiaryRequest request) {
        UUID id = UUID.randomUUID();
        commands.sendAndWait(new CreateBeneficiary(id, request.lastName(), request.firstName(), request.rib(), request.personType()));
        return id;
    }

    public List<BeneficiaryView> list() {
        return repository.findAll();
    }

    public BeneficiaryView get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
