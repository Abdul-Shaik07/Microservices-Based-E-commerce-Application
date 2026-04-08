package com.cart.cartservice.consumer;
import com.cart.cartservice.service.ICartService;
import com.orderservice.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final ICartService iCartService;
    private final static Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @KafkaListener(topics = "order-topic-v2", groupId = "cart-group-v2")
    public void consume(OrderPlacedEvent orderPlacedEvent) {
        Long userId = orderPlacedEvent.getUserId();
        try {
            iCartService.clearCart(userId);
            log.info("Cart cleared via Kafka for user: {}", userId);
        } catch (Exception e) {
            log.error("❌ Error clearing cart for user {}", userId, e);

        }




    }
}
