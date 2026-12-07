package ma.enset.banque.transfer.repository;

import java.util.UUID;
import ma.enset.banque.transfer.entity.TransferView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<TransferView, UUID> {}
