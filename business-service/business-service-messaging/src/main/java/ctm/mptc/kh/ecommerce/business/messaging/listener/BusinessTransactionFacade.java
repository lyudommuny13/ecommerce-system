package ctm.mptc.kh.ecommerce.business.messaging.listener;

import ctm.mptc.kh.ecommerce.business.domain.dto.ReduceStockCommand;
import ctm.mptc.kh.ecommerce.business.domain.dto.RestoreStockCommand;
import ctm.mptc.kh.ecommerce.business.domain.usecase.ReduceStockUseCase;
import ctm.mptc.kh.ecommerce.business.domain.usecase.RestoreStockUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BusinessTransactionFacade {
    private final ReduceStockUseCase reduceStockUseCase;
    private final RestoreStockUseCase restoreStockUseCase;

    @Transactional
    public void reduceStock(ReduceStockCommand command) {
        reduceStockUseCase.execute(command);
    }

    @Transactional
    public void restoreStock(RestoreStockCommand command) {
        restoreStockUseCase.execute(command);
    }
}
