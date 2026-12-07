package ma.enset.banque.transfer.event;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;

public record TransferCreated(UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount, String description, TransferType type, Instant date, TransferStatus status) {}
