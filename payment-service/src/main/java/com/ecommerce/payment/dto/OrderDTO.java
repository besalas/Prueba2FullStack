package com.ecommerce.payment.dto;

import lombok.Data;

@Data
public class OrderDTO {
    private Long id;
    private Double totalAmount; 
    private String status;
}