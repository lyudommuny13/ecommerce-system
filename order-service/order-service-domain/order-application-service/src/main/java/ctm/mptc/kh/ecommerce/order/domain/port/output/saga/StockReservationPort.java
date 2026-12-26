package ctm.mptc.kh.ecommerce.order.domain.port.output.saga;

import ctm.mptc.kh.ecommerce.order.domain.dto.CommandOrderItem;

import java.util.List;
import java.util.UUID;

public interface StockReservationPort {
    void reduceStock(UUID orderId, UUID businessId, List<CommandOrderItem> items);
    void restoreStock(UUID orderId, UUID businessId, List<CommandOrderItem> items);
}
