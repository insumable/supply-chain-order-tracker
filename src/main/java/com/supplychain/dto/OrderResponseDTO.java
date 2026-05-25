package com.supplychain.dto;

import lombok.*;
import com.supplychain.entity.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {
    private UUID id;
    private String customerName;
    private String customerEmail;
    private List<OrderItemDTO> items;
    private OrderStatus currentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}