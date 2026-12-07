package ma.enset.banque.beneficiary.entity;

import java.util.UUID;
import ma.enset.banque.beneficiary.dto.*;
import jakarta.persistence.*;

@Entity
public class BeneficiaryView {
    @Id
    private UUID id;
    private String lastName;
    private String firstName;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType personType;

    protected BeneficiaryView() {}

    public BeneficiaryView(UUID id, String lastName, String firstName, String rib, PersonType personType) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.rib = rib;
        this.personType = personType;
    }

    public UUID getId() { return id; }
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public String getRib() { return rib; }
    public PersonType getPersonType() { return personType; }
}
