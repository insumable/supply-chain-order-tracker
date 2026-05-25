package com.supplychain.kafka;

import com.supplychain.entity.OrderStatus;
import com.supplychain.entity.OrderStatusEvent;
import com.supplychain.dto.OrderStatusEventDTO;
import com.supplychain.dto.OrderStatusEventMapper;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OrderStatusEventMapper eventMapper;

    public void publishOrderPlaced(UUID orderId) {
        sendMessage("order.placed", orderId.toString(), OrderStatus.PLACED);
    }

    public void publishOrderStatusUpdated(OrderStatusEvent event) {
        OrderStatusEventDTO dto = eventMapper.orderStatusEventToOrderStatusEventDTO(event);
        sendMessage("order.status.updated", event.getOrderId().toString(), dto);
    }

    public void publishOrderCancelled(UUID orderId) {
        sendMessage("order.cancelled", orderId.toString(), OrderStatus.CANCELLED);
    }

    private void sendMessage(String topic, String key, Object value) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, value);
        kafkaTemplate.send(record);
    }
}