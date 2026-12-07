package ma.enset.banque.transfer.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransferRequest(
    @NotNull UUID beneficiaryId,
    @NotBlank @Pattern(regexp = "[0-9]{24}") String sourceRib,
    @NotNull @Digits(integer = 15, fraction = 2) BigDecimal amount,
    @Size(max = 500) String description,
    @NotNull TransferType type
) {}
