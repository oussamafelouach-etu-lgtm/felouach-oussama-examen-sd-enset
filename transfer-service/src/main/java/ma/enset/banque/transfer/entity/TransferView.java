package ma.enset.banque.transfer.entity;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.banque.transfer.dto.*;
import jakarta.persistence.*;

@Entity
public class TransferView {
    @Id
    private UUID id;
    private UUID beneficiaryId;
    private String sourceRib;
    @Column(precision = 17, scale = 2)
    private BigDecimal amount;
    @Column(length = 500)
    private String description;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    protected TransferView() {}

    public TransferView(UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount, String description, TransferType type, Instant date, TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.date = date;
        this.status = status;
    }

    public UUID getId() { return id; }
    public UUID getBeneficiaryId() { return beneficiaryId; }
    public String getSourceRib() { return sourceRib; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public TransferType getType() { return type; }
    public Instant getDate() { return date; }
    public TransferStatus getStatus() { return status; }

    public void changeStatus(TransferStatus status) { this.status = status; }
}
