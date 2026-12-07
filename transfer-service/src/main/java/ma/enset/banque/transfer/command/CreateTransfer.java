package ma.enset.banque.transfer.command;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateTransfer(@TargetAggregateIdentifier UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount, String description, TransferType type, Instant date) {}
