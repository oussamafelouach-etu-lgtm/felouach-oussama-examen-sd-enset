package ma.enset.banque.beneficiary.repository;

import java.util.UUID;
import ma.enset.banque.beneficiary.entity.BeneficiaryView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryView, UUID> {}
