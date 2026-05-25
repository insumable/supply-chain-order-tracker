package com.supplychain;

import com.supplychain.dto.OrderItemDTO;
import com.supplychain.dto.OrderRequestDTO;
import com.supplychain.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final OrderService orderService;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Seed 3 sample orders
            OrderRequestDTO order1 = OrderRequestDTO.builder()
                    .customerName("John Doe")
                    .customerEmail("john@example.com")
                    .items(java.util.List.of(
                            OrderItemDTO.builder()
                                    .productName("Laptop")
                                    .quantity(1)
                                    .price(new BigDecimal("1500.00"))
                                    .build(),
                            OrderItemDTO.builder()
                                    .productName("Mouse")
                                    .quantity(2)
                                    .price(new BigDecimal("25.00"))
                                    .build()
                    ))
                    .build();

            OrderRequestDTO order2 = OrderRequestDTO.builder()
                    .customerName("Jane Smith")
                    .customerEmail="jane@example.com"
                    .items(java.util.List.of(
                            OrderItemDTO.builder()
                                    .productName("Smartphone")
                                    .quantity(1)
                                    .price(new BigDecimal("800.00"))
                                    .build(),
                            OrderItemDTO.builder()
                                    .productName("Case")
                                    .quantity(1)
                                    .price(new BigDecimal("20.00"))
                                    .build()
                    ))
                    .build();

            OrderRequestDTO order3 = OrderRequestDTO.builder()
                    .customerName("Bob Johnson")
                    .customerEmail="bob@example.com"
                    .items(java.util.List.of(
                            OrderItemDTO.builder()
                                    .productName("Headphones")
                                    .quantity(1)
                                    .price(new BigDecimal("150.00"))
                                    .build()
                    ))
                    .build();

            orderService.createOrder(order1);
            orderService.createOrder(order2);
            orderService.createOrder(order3);

            System.out.println("Sample orders seeded successfully.");
        };
    }
}