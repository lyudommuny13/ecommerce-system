package ctm.mptc.kh.ecommerce.payment.domain.port.output.repository;

import ctm.mptc.kh.ecommerce.domain.valueobject.CustomerId;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditEntry;

import java.util.Optional;

public interface CreditEntityRepository {
    Optional<CreditEntry> findByCustomerId(CustomerId customerId);

    CreditEntry save(CreditEntry creditEntry);
}
