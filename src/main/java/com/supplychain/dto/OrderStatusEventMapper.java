package com.supplychain.dto;

import com.supplychain.entity.OrderStatusEvent;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderStatusEventMapper {

    OrderStatusEventMapper INSTANCE = Mappers.getMapper(OrderStatusEventMapper.class);

    OrderStatusEventDTO orderStatusEventToOrderStatusEventDTO(OrderStatusEvent event);

    List<OrderStatusEventDTO> orderStatusEventListToOrderStatusEventDTOList(List<OrderStatusEvent> events);
}