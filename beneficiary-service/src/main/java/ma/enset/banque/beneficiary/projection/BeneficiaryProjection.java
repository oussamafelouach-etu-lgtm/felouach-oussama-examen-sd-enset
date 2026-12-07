package ma.enset.banque.beneficiary.projection;

import ma.enset.banque.beneficiary.entity.BeneficiaryView;
import ma.enset.banque.beneficiary.event.*;
import ma.enset.banque.beneficiary.repository.BeneficiaryRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("beneficiary-projection")
public class BeneficiaryProjection {
    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreated event) {
        repository.save(new BeneficiaryView(event.id(), event.lastName(), event.firstName(), event.rib(), event.personType()));
    }
}
