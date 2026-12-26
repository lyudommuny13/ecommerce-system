package ctm.mptc.kh.ecommerce.business.messaging.listener;

import ctm.mptc.kh.ecommerce.business.domain.dto.ReduceStockCommand;
import ctm.mptc.kh.ecommerce.business.domain.dto.StockItemCommand;
import ctm.mptc.kh.ecommerce.saga.SagaReply;
import ctm.mptc.kh.ecommerce.saga.SagaTopics;
import ctm.mptc.kh.ecommerce.saga.StockSagaCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQReplyListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = SagaTopics.BUSINESS_REDUCE_STOCK,
        consumerGroup = "${spring.application.name}-reduce-stock-group"
)
public class BusinessReduceStockListener implements RocketMQReplyListener<StockSagaCommand, SagaReply> {
    private final BusinessTransactionFacade facade;

    @Override
    public SagaReply onMessage(StockSagaCommand msg) {
        log.info("ReduceStock received for orderId={}", msg.orderId());
        try {
            ReduceStockCommand cmd = ReduceStockCommand.builder()
                    .orderId(msg.orderId())
                    .businessId(msg.businessId())
                    .items(msg.items().stream()
                            .map(i -> new StockItemCommand(i.productId(), i.quantity()))
                            .toList())
                    .build();
            facade.reduceStock(cmd);
            return SagaReply.ok(msg.orderId());
        } catch (Exception ex) {
            log.error("ReduceStock failed for orderId={}: {}", msg.orderId(), ex.getMessage());
            return SagaReply.fail(msg.orderId(), "STOCK_REDUCE_FAILED", ex.getMessage());
        }
    }
}
