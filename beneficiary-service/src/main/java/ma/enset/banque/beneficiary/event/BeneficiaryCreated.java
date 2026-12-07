package ma.enset.banque.beneficiary.event;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;

public record BeneficiaryCreated(UUID id, String lastName, String firstName, String rib, PersonType personType) {}
