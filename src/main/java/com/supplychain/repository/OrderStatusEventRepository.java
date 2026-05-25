package com.supplychain.repository;

import com.supplychain.entity.OrderStatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderStatusEventRepository extends JpaRepository<OrderStatusEvent, UUID> {

    @Query("SELECT e FROM OrderStatusEvent e WHERE e.orderId = :orderId ORDER BY e.changedAt")
    List<OrderStatusEvent> findByOrderIdOrderByChangedAt(@Param("orderId") UUID orderId);
}