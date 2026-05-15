package com.ecommerce.payment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PaymentResponseDTO {
    private Long id;
    private Long orderId;
    private String customerEmail;
    private Double amount;
    private String paymentMethod;
    private String status;
    private LocalDateTime paymentDate;
}