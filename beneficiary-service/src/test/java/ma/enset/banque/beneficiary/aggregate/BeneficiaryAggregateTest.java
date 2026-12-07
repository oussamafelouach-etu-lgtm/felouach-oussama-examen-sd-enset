package ma.enset.banque.beneficiary.aggregate;

import java.util.UUID;
import ma.enset.banque.beneficiary.command.*;
import ma.enset.banque.beneficiary.dto.*;
import ma.enset.banque.beneficiary.event.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {
    private final AggregateTestFixture<BeneficiaryAggregate> fixture =
        new AggregateTestFixture<>(BeneficiaryAggregate.class);
    private final UUID id = UUID.randomUUID();
    private final String rib = "000000000000000000000098";

    @Test
    void acceptsValidRib() {
        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiary(id, "Mansouri", "Salma", rib, PersonType.PHYSICAL))
            .expectSuccessfulHandlerExecution()
            .expectEvents(new BeneficiaryCreated(id, "Mansouri", "Salma", rib, PersonType.PHYSICAL));
    }

    @Test
    void rejectsInvalidRib() {
        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiary(id, "Mansouri", "Salma", "000000000000000000000099", PersonType.PHYSICAL))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }
}
