package ma.enset.banque.transfer.command;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeTransferStatus(@TargetAggregateIdentifier UUID id, TransferStatus status) {}
