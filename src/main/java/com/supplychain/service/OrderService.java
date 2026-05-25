package com.supplychain.service;

import com.supplychain.dto.OrderRequestDTO;
import com.supplychain.dto.OrderResponseDTO;
import com.supplychain.dto.StatusUpdateRequestDTO;
import com.supplychain.dto.OrderStatusEventDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

public interface OrderService {

    OrderResponseDTO createOrder(OrderRequestDTO dto);

    Page<OrderResponseDTO> getAllOrders(int page, int size);

    OrderResponseDTO getOrderById(UUID id);

    OrderResponseDTO updateOrderStatus(UUID id, StatusUpdateRequestDTO dto);

    OrderResponseDTO cancelOrder(UUID id);

    List<OrderStatusEventDTO> getOrderHistory(UUID id);
}