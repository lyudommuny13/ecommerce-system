package ctm.mptc.kh.ecommerce.business.domain.dto;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record RestoreStockCommand(
        UUID orderId,
        UUID businessId,
        List<StockItemCommand> items
) {
}
