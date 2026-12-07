package ma.enset.banque.beneficiary.aggregate;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;
import ma.enset.banque.beneficiary.command.*;
import ma.enset.banque.beneficiary.event.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private UUID id;

    protected BeneficiaryAggregate() {}

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiary command) {
        if (!validRib(command.rib())) {
            throw new IllegalArgumentException("RIB bénéficiaire invalide.");
        }
        apply(new BeneficiaryCreated(command.id(), command.lastName(), command.firstName(), command.rib(), command.personType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreated event) {
        id = event.id();
    }

    private boolean validRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}")
            && new java.math.BigInteger(rib).mod(java.math.BigInteger.valueOf(97)).equals(java.math.BigInteger.ONE);
    }
}
