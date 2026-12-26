package ctm.mptc.kh.ecommerce.business.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "business_saga_logs")
@IdClass(BusinessSagaLogIdEntity.class)
public class BusinessSagaLogEntity {
    @Id private UUID orderId;
    @Id private String action;
    private String status;
    private Instant updatedAt;
}
