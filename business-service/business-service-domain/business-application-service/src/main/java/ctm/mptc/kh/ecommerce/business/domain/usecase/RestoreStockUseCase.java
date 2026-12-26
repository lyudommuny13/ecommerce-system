package ctm.mptc.kh.ecommerce.business.domain.usecase;

import ctm.mptc.kh.ecommerce.business.domain.dto.RestoreStockCommand;
import ctm.mptc.kh.ecommerce.business.domain.dto.StockItemCommand;
import ctm.mptc.kh.ecommerce.business.domain.entity.Product;
import ctm.mptc.kh.ecommerce.business.domain.exception.BusinessDomainException;
import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessRepository;
import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessSagaLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class RestoreStockUseCase {
    private final BusinessRepository businessRepository;
    private final BusinessSagaLogRepository sagaLogRepository;

    public void execute(RestoreStockCommand command) {
        Optional<String> status = sagaLogRepository.findStatus(command.orderId(), ReduceStockUseCase.ACTION);
        if (status.isEmpty()) {
            // Empty compensation safeguard
            sagaLogRepository.saveStatus(
                    command.orderId(), ReduceStockUseCase.ACTION, BusinessSagaLogRepository.COMPENSATED);
            log.warn("Empty compensation recorded for orderId={}", command.orderId());
            return;
        }
        if (BusinessSagaLogRepository.COMPENSATED.equals(status.get())) {
            log.info("Idempotent compensation replay ignored for orderId={}", command.orderId());
            return;
        }

        for (StockItemCommand item : command.items()) {
            Product product = businessRepository
                    .findProductForUpdate(command.businessId(), item.productId())
                    .orElseThrow(() -> new BusinessDomainException(
                            "Product not found for business=" + command.businessId()
                                    + " product=" + item.productId()));
            product.restoreStock(item.quantity());
            businessRepository.saveProductStock(command.businessId(), product);
        }

        sagaLogRepository.saveStatus(
                command.orderId(), ReduceStockUseCase.ACTION, BusinessSagaLogRepository.COMPENSATED);
        log.info("Restored stock successfully for orderId={}", command.orderId());
    }
}
