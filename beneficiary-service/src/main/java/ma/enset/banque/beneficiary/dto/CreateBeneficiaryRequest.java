package ma.enset.banque.beneficiary.dto;

import jakarta.validation.constraints.*;

public record CreateBeneficiaryRequest(
    @NotBlank @Size(max = 120) String lastName,
    @NotBlank @Size(max = 120) String firstName,
    @NotBlank @Pattern(regexp = "[0-9]{24}") String rib,
    @NotNull PersonType personType
) {}
