package ctm.mptc.kh.ecommerce.customer.domain.port.ouput;

import ctm.mptc.kh.ecommerce.core.PageResponse;
import ctm.mptc.kh.ecommerce.customer.domain.dto.CustomerResult;
import ctm.mptc.kh.ecommerce.customer.domain.entity.Customer;
import ctm.mptc.kh.ecommerce.domain.valueobject.CustomerId;

import java.nio.channels.FileChannel;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    PageResponse<CustomerResult> findAll(int page, int size);

    CustomerResult save(Customer customer);

    Optional<Customer> findById(CustomerId customerId);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<CustomerResult> findByIdWithCache(CustomerId customerId);

    void deleteById(CustomerId customerId);
}
