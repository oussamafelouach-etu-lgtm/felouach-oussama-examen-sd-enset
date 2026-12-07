package ma.enset.banque.transfer.aggregate;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import ma.enset.banque.transfer.command.*;
import ma.enset.banque.transfer.event.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {
    @AggregateIdentifier
    private UUID id;
    private TransferStatus status;

    protected TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(CreateTransfer command) {
        if (command.amount() == null || command.amount().compareTo(new BigDecimal("100")) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH.");
        }
        if (!hasFunds(command.sourceRib(), command.amount())) {
            throw new IllegalArgumentException("Solde du compte débité insuffisant ou compte invalide.");
        }
        apply(new TransferCreated(command.id(), command.beneficiaryId(), command.sourceRib(), command.amount(), command.description(), command.type(), command.date(), TransferStatus.PENDING));
    }

    @EventSourcingHandler
    public void on(TransferCreated event) {
        id = event.id();
        status = event.status();
    }

    @CommandHandler
    public void handle(ChangeTransferStatus command) {
        if (status != TransferStatus.PENDING || command.status() == null
                || command.status() == TransferStatus.PENDING) {
            throw new IllegalStateException("Transition de virement interdite.");
        }
        apply(new TransferStatusChanged(id, command.status()));
    }

    @EventSourcingHandler
    public void on(TransferStatusChanged event) {
        status = event.status();
    }

    private boolean hasFunds(String sourceRib, BigDecimal amount) {
        return sourceRib != null && sourceRib.matches("[0-9]{24}")
            && amount.compareTo(new BigDecimal("10000.00")) <= 0;
    }
}
