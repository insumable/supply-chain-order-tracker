package com.supplychain.dto;

import com.supplychain.entity.Order;
import com.supplychain.entity.OrderItem;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    OrderResponseDTO orderToOrderResponseDTO(Order order);

    Order orderRequestDTOToOrder(OrderRequestDTO dto);

    List<OrderItemDTO> orderItemListToOrderItemDTOList(List<OrderItem> items);

    List<OrderItem> orderItemDTOListToOrderItemList(List<OrderItemDTO> dtos);
}