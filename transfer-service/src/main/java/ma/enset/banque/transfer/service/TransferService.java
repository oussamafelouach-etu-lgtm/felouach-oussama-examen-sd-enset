package ma.enset.banque.transfer.service;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import java.util.List;
import ma.enset.banque.transfer.command.*;
import ma.enset.banque.transfer.entity.TransferView;
import ma.enset.banque.transfer.repository.TransferRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class TransferService {
    private final CommandGateway commands;
    private final TransferRepository repository;

    public TransferService(CommandGateway commands, TransferRepository repository) {
        this.commands = commands;
        this.repository = repository;
    }

    public UUID create(CreateTransferRequest request) {
        UUID id = UUID.randomUUID();
        commands.sendAndWait(new CreateTransfer(id, request.beneficiaryId(), request.sourceRib(), request.amount(), request.description(), request.type(), Instant.now()));
        return id;
    }

    public void updateStatus(UUID id, UpdateTransferStatus request) {
        commands.sendAndWait(new ChangeTransferStatus(id, request.status()));
    }

    public List<TransferView> list() {
        return repository.findAll();
    }

    public TransferView get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
