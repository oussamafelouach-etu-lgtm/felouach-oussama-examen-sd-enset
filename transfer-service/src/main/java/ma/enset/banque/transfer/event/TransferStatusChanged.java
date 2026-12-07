package ma.enset.banque.transfer.event;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;

public record TransferStatusChanged(UUID id, TransferStatus status) {}
