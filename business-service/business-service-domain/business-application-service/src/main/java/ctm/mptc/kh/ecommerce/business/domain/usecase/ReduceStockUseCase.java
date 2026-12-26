package ctm.mptc.kh.ecommerce.business.domain.usecase;

import ctm.mptc.kh.ecommerce.business.domain.dto.ReduceStockCommand;
import ctm.mptc.kh.ecommerce.business.domain.dto.StockItemCommand;
import ctm.mptc.kh.ecommerce.business.domain.entity.Product;
import ctm.mptc.kh.ecommerce.business.domain.exception.BusinessDomainException;
import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessRepository;
import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessSagaLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@RequiredArgsConstructor
@Component
@Slf4j
public class ReduceStockUseCase {
    public static final String ACTION = "REDUCE_STOCK";

    private final BusinessRepository businessRepository;
    private final BusinessSagaLogRepository sagaLogRepository;

    public void execute(ReduceStockCommand command) {
        Optional<String> status = sagaLogRepository.findStatus(command.orderId(), ACTION);
        if (status.isPresent()) {
            if (BusinessSagaLogRepository.EXECUTED.equals(status.get())) {
                log.info("Idempotent replay ignored for ReduceStock orderId={}", command.orderId());
                return;
            }
            if (BusinessSagaLogRepository.COMPENSATED.equals(status.get())) {
                throw new BusinessDomainException(
                        "Anti-suspension: stock already compensated for orderId=" + command.orderId());
            }
        }

        for (StockItemCommand item : command.items()) {
            Product product = businessRepository
                    .findProductForUpdate(command.businessId(), item.productId())
                    .orElseThrow(() -> new BusinessDomainException(
                            "Product not found for business=" + command.businessId()
                                    + " product=" + item.productId()));
            product.reduceStock(item.quantity());
            businessRepository.saveProductStock(command.businessId(), product);
        }

        sagaLogRepository.saveStatus(command.orderId(), ACTION, BusinessSagaLogRepository.EXECUTED);
        log.info("Reduced stock successfully for orderId={}", command.orderId());
    }
}
