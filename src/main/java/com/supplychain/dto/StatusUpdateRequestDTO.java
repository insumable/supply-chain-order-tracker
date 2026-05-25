package com.supplychain.dto;

import lombok.*;
import com.supplychain.entity.OrderStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateRequestDTO {
    private OrderStatus status;
    private String reason;
}