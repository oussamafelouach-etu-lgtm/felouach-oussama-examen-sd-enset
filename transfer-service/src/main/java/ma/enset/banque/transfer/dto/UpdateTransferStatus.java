package ma.enset.banque.transfer.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTransferStatus(@NotNull TransferStatus status) {}
