package com.example.order_serive.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ProductResponse {

    private Long id;
    private String name;
    private double price;

    @JsonProperty("quantity")  // Map JSON "quantity" to this field
    private Integer availableQuantity;
}