package ma.enset.banque.transfer.projection;

import ma.enset.banque.transfer.entity.TransferView;
import ma.enset.banque.transfer.event.*;
import ma.enset.banque.transfer.repository.TransferRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("transfer-projection")
public class TransferProjection {
    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreated event) {
        repository.save(new TransferView(event.id(), event.beneficiaryId(), event.sourceRib(), event.amount(), event.description(), event.type(), event.date(), event.status()));
    }

    @EventHandler
    public void on(TransferStatusChanged event) {
        TransferView transfer = repository.findById(event.id()).orElseThrow();
        transfer.changeStatus(event.status());
        repository.save(transfer);
    }
}
