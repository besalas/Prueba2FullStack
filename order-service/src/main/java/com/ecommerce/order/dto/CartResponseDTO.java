package com.ecommerce.order.dto;

import java.math.BigDecimal;

public record CartResponseDTO(
    Long cartId,
    Long userId,
    BigDecimal totalPrice 
) {}