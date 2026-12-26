package ctm.mptc.kh.ecommerce.saga;

import java.util.UUID;

public record StockSagaItem(
        UUID productId,
        Integer quantity
) {}
