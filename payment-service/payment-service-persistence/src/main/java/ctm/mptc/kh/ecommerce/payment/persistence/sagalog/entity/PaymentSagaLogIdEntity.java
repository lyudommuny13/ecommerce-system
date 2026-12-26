package ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PaymentSagaLogIdEntity implements Serializable {
    private UUID orderId;
    private String action;
}
