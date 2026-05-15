package com.ecommerce.order.dto;

import jakarta.validation.constraints.NotNull;

public record OrderRequest(
    @NotNull(message = "El ID del usuario es obligatorio")
    Long userId
) {}