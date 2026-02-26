package com.example.order_serive.service;

import com.example.order_serive.dto.ProductResponse;
import com.example.order_serive.entity.Order;
import com.example.order_serive.entity.OrderStatus;
import com.example.order_serive.repository.OrderRepository;
import com.example.order_serive.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final JwtService jwtService;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Autowired
    private JavaMailSender mailSender;

    // Queue to hold orders for notification
    private final BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>();

    @PostConstruct
    public void startNotificationThread() {
        new Thread(() -> {
            while (true) {
                try {
                    Order order = orderQueue.take(); // waits if queue is empty
                    System.out.println("=== Notification Thread ===");
                    System.out.println("Sending email to: " + order.getUsername());

                    SimpleMailMessage message = new SimpleMailMessage();
                    message.setTo(order.getUsername()); // email from order
                    message.setSubject("Order Created");
                    message.setText("Your order with product ID " + order.getProductId() +
                            " has been successfully created with quantity " + order.getQuantity());
                    mailSender.send(message);

                    System.out.println("Email sent to " + order.getUsername());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    public Order createOrder(Long productId,
                             int quantity,
                             String token) {

        String username = jwtService.extractUsername(token);
        System.out.println("=== OrderService.createOrder ===");
        System.out.println("Username from token: " + username);
        System.out.println("Product ID: " + productId);
        System.out.println("Requested quantity: " + quantity);

        ProductResponse product = webClientBuilder.build()
                .get()
                .uri("http://localhost:8090/products/{id}", productId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(ProductResponse.class)
                .block();

        if (product == null || product.getAvailableQuantity() == null) {
            throw new RuntimeException("Product not found or quantity is null");
        }

        if (product.getAvailableQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product ID " + productId);
        }

        Order order = new Order();
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setUsername(username);
        order.setStatus(OrderStatus.CREATED);

        Order savedOrder = repository.save(order);
        System.out.println("Order created successfully: " + savedOrder.getId());

        // Add to queue for notification
        orderQueue.add(savedOrder);

        return savedOrder;
    }
}