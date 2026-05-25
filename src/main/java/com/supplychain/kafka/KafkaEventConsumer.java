package com.supplychain.kafka;

import com.supplychain.entity.OrderStatus;
import com.supplychain.entity.OrderStatusEvent;
import com.supplychain.repository.OrderStatusEventRepository;
import com.supplychain.dto.OrderStatusEventMapper;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KafkaEventConsumer {

    private final OrderStatusEventRepository eventRepository;
    private final OrderStatusEventMapper eventMapper;

    @KafkaListener(topics = "order.placed", groupId = "supply-chain-group")
    public void listenOrderPlaced(ConsumerRecord<String, String> record) {
        String orderIdStr = record.key();
        String statusStr = record.value();
        UUID orderId = UUID.fromString(orderIdStr);
        OrderStatus status = OrderStatus.valueOf(statusStr);

        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderId(orderId)
                .fromStatus(null)
                .toStatus(status)
                .reason(null)
                .build();
        eventRepository.save(event);
    }

    @KafkaListener(topics = "order.status.updated", groupId = "supply-chain-group")
    public void listenOrderStatusUpdated(ConsumerRecord<String, OrderStatusEventDTO> record) {
        String orderIdStr = record.key();
        OrderStatusEventDTO dto = record.value();
        UUID orderId = UUID.fromString(orderIdStr);

        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderId(orderId)
                .fromStatus(dto.getFromStatus())
                .toStatus(dto.getToStatus())
                .changedAt(dto.getChangedAt())
                .reason(dto.getReason())
                .build();
        eventRepository.save(event);
    }

    @KafkaListener(topics = "order.cancelled", groupId = "supply-chain-group")
    public void listenOrderCancelled(ConsumerRecord<String, String> record) {
        String orderIdStr = record.key();
        String statusStr = record.value();
        UUID orderId = UUID.fromString(orderIdStr);
        OrderStatus status = OrderStatus.valueOf(statusStr);

        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderId(orderId)
                .fromStatus(null)
                .toStatus(status)
                .reason(null)
                .build();
        eventRepository.save(event);
    }
}