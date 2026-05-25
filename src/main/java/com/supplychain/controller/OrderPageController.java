package com.supplychain.controller;

import com.supplychain.dto.OrderResponseDTO;
import com.supplychain.dto.OrderStatusEventDTO;
import com.supplychain.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathParam;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class OrderPageController {

    private final OrderService orderService;

    @GetMapping("/")
    public String home(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size) {
        Page<OrderResponseDTO> orders = orderService.getAllOrders(page, size);
        model.addAttribute("orders", orders.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orders.getTotalPages());
        model.addAttribute("size", size);
        // Auto-refresh every 10 seconds via meta tag in HTML
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable UUID id, Model model) {
        OrderResponseDTO order = orderService.getOrderById(id);
        List<OrderStatusEventDTO> history = orderService.getOrderHistory(id);
        model.addAttribute("order", order);
        model.addAttribute("history", history);
        return "order-detail";
    }
}