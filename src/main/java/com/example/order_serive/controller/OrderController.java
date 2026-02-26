package com.example.order_serive.controller;

import com.example.order_serive.dto.OrderRequest;
import com.example.order_serive.entity.Order;
import com.example.order_serive.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/debug")
    public String debug(Authentication authentication) {
        System.out.println("=== /orders/debug ===");
        if (authentication != null) {
            System.out.println("Auth object: " + authentication);
            System.out.println("Username: " + authentication.getName());
            System.out.println("Authorities: " + authentication.getAuthorities());
        } else {
            System.out.println("Authentication is null");
        }
        return "Check console";
    }

    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody OrderRequest orderRequest,
            Authentication authentication) {

        System.out.println("=== /orders/create ===");
        System.out.println("Authentication: " + authentication);

        if (authentication != null) {
            System.out.println("Username from Auth: " + authentication.getName());
            System.out.println("Authorities from Auth: " + authentication.getAuthorities());
        } else {
            System.out.println("Authentication is null");
        }

        // Use username from JWT, no need to pass separately
        String username = authentication.getName();

        Order order = orderService.createOrder(
                orderRequest.getProductId(),
                orderRequest.getQuantity(),

                authHeader.replace("Bearer ", "")
        );

        return ResponseEntity.ok(order);
    }
}