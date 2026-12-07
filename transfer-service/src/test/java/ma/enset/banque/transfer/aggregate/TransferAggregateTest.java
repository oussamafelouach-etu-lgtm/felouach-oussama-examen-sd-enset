package ma.enset.banque.transfer.aggregate;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.command.*;
import ma.enset.banque.transfer.dto.*;
import ma.enset.banque.transfer.event.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

class TransferAggregateTest {
    private final AggregateTestFixture<TransferAggregate> fixture =
        new AggregateTestFixture<>(TransferAggregate.class);
    private final UUID id = UUID.randomUUID();
    private final String rib = "000000000000000000000098";

    private final UUID beneficiaryId = UUID.randomUUID();
    private final Instant date = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void createsPendingTransfer() {
        fixture.givenNoPriorActivity()
            .when(create("100.01"))
            .expectSuccessfulHandlerExecution()
            .expectEvents(created());
    }

    @Test
    void rejectsAmountAtThreshold() {
        fixture.givenNoPriorActivity()
            .when(create("100.00"))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }

    @Test
    void rejectsInsufficientFunds() {
        fixture.givenNoPriorActivity()
            .when(create("10000.01"))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(value = TransferStatus.class, names = "PENDING",
        mode = org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE)
    void acceptsTerminalTransition(TransferStatus target) {
        fixture.given(created())
            .when(new ChangeTransferStatus(id, target))
            .expectSuccessfulHandlerExecution()
            .expectEvents(new TransferStatusChanged(id, target));
    }

    @Test
    void rejectsTransitionFromTerminalStatus() {
        fixture.given(created(), new TransferStatusChanged(id, TransferStatus.CANCELED))
            .when(new ChangeTransferStatus(id, TransferStatus.EXECUTED))
            .expectException(IllegalStateException.class)
            .expectNoEvents();
    }

    private CreateTransfer create(String amount) {
        return new CreateTransfer(id, beneficiaryId, rib, new BigDecimal(amount), "Loyer", TransferType.NORMAL, date);
    }

    private TransferCreated created() {
        return new TransferCreated(id, beneficiaryId, rib, new BigDecimal("100.01"), "Loyer",
            TransferType.NORMAL, date, TransferStatus.PENDING);
    }
}
