package ctm.mptc.kh.ecommerce.business.domain.dto;

import java.util.UUID;

public record StockItemCommand(UUID productId, Integer quantity) {
}
