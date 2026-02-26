package com.example.order_serive.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import com.example.order_serive.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}