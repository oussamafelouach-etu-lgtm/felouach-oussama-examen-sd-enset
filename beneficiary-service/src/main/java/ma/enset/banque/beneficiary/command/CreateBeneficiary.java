package ma.enset.banque.beneficiary.command;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiary(@TargetAggregateIdentifier UUID id, String lastName, String firstName, String rib, PersonType personType) {}
