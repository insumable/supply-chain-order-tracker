package com.supplychain.service;

import com.supplychain.dto.*;
import com.supplychain.entity.Order;
import com.supplychain.entity.OrderItem;
import com.supplychain.entity.OrderStatus;
import com.supplychain.entity.OrderStatusEvent;
import com.supplychain.exception.*;
import com.supplychain.repository.OrderRepository;
import com.supplychain.repository.OrderStatusEventRepository;
import com.supplychain.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderStatusEventRepository eventRepository;
    private final KafkaEventPublisher kafkaPublisher;
    private final OrderMapper orderMapper;
    private final OrderStatusEventMapper eventMapper;

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO dto) {
        Order order = orderMapper.orderRequestDTOToOrder(dto);
        // Set the items and set the order reference in each item
        if (dto.getItems() != null) {
            List<OrderItem> items = dto.getItems().stream()
                    .map(itemDto -> {
                        OrderItem item = OrderItem.builder()
                                .productName(itemDto.getProductName())
                                .quantity(itemDto.getQuantity())
                                .price(itemDto.getPrice())
                                .order(order)
                                .build();
                        return item;
                    })
                    .collect(Collectors.toList());
            order.setItems(items);
        }
        // Set initial status
        order.setCurrentStatus(OrderStatus.PLACED);
        Order savedOrder = orderRepository.save(order);

        // Publish order.placed event
        kafkaPublisher.publishOrderPlaced(savedOrder.getId());

        return orderMapper.orderToOrderResponseDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> ordersPage = orderRepository.findAll(pageable);
        return ordersPage.map(orderMapper::orderToOrderResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        return orderMapper.orderToOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO updateOrderStatus(UUID id, StatusUpdateRequestDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        OrderStatus currentStatus = order.getCurrentStatus();
        OrderStatus newStatus = dto.getStatus();

        // Validate transition
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Invalid transition from " + currentStatus + " to " + newStatus);
        }

        // Check if order is already finalized
        if (isFinalized(currentStatus)) {
            throw new OrderAlreadyFinalizedException(
                    "Cannot update order that is " + currentStatus);
        }

        // Update order status
        order.setCurrentStatus(newStatus);
        Order savedOrder = orderRepository.save(order);

        // Create and publish order.status.updated event
        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderId(savedOrder.getId())
                .fromStatus(currentStatus)
                .toStatus(newStatus)
                .reason(dto.getReason())
                .build();
        // Note: We are not saving the event here because the consumer will do it.
        // But we need to publish the event for the consumer to persist.
        kafkaPublisher.publishOrderStatusUpdated(event);

        return orderMapper.orderToOrderResponseDTO(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        OrderStatus currentStatus = order.getCurrentStatus();

        // Cancellation allowed only if status is PLACED or PACKED
        if (currentStatus != OrderStatus.PLACED && currentStatus != OrderStatus.PACKED) {
            throw new OrderAlreadyFinalizedException(
                    "Cannot cancel order that is " + currentStatus);
        }

        // Update order status to CANCELLED
        order.setCurrentStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);

        // Publish order.cancelled event
        kafkaPublisher.publishOrderCancelled(savedOrder.getId());

        return orderMapper.orderToOrderResponseDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderStatusEventDTO> getOrderHistory(UUID id) {
        // Verify order exists
        orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        List<OrderStatusEvent> events = eventRepository.findByOrderIdOrderByChangedAt(id);
        return eventMapper.orderStatusEventListToOrderStatusEventDTOList(events);
    }

    /**
     * Check if the transition from currentStatus to newStatus is valid.
     * Valid transitions: PLACED -> PACKED, PACKED -> SHIPPED, SHIPPED -> DELIVERED
     */
    private boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        return switch (currentStatus) {
            case PLACED -> newStatus == OrderStatus.PACKED;
            case PACKED -> newStatus == OrderStatus.SHIPPED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false; // No transitions from final states
        };
    }

    /**
     * Check if the order is in a final state (DELIVERED or CANCELLED)
     */
    private boolean isFinalized(OrderStatus status) {
        return status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED;
    }
}