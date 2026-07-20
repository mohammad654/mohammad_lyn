package com.store.infrastructure.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderCreatedEvent extends ApplicationEvent {
    private final Long orderId;
    private final String orderNumber;
    private final Long userId;

    public OrderCreatedEvent(Object source, Long orderId, String orderNumber, Long userId) {
        super(source);
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.userId = userId;
    }
}
