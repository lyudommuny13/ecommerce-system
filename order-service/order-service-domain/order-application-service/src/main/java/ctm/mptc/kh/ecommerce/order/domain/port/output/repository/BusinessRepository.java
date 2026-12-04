package ctm.mptc.kh.ecommerce.order.domain.port.output.repository;

import ctm.mptc.kh.ecommerce.order.domain.entity.Business;

import java.util.Optional;

public interface BusinessRepository {
    Optional<Business> findBusiness(Business business);
}
