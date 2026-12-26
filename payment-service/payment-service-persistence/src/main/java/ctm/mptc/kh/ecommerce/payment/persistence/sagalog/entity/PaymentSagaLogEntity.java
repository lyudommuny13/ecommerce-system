package ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@IdClass(PaymentSagaLogIdEntity.class)
@Entity
@Table(name = "payment_saga_logs")
public class PaymentSagaLogEntity {

    @Id
    private UUID orderId;

    @Id
    private String action;

    private String status;

    private Instant updatedAt;
}
