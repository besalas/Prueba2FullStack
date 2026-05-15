package com.ecommerce.order.services;

import com.ecommerce.order.dto.CartResponseDTO;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;

    @Transactional
    public Order createOrder(OrderRequest request) {
        log.info("iniciando creacion de orden para el usuario: {}", request.userId());

        CartResponseDTO cartResponse = webClientBuilder.build().get()
                .uri("http://localhost:8092/api/v1/cart/" + request.userId())
                .retrieve()
                .bodyToMono(CartResponseDTO.class)
                .block();

        if (cartResponse == null || cartResponse.totalPrice().doubleValue() == 0) {
            log.error("el carrito del usuario {} esta vacio o no existe", request.userId());
            throw new RuntimeException("El carrito está vacío o no existe");
        }

        Order order = Order.builder()
                .userId(request.userId())
                .totalAmount(cartResponse.totalPrice())
                .status("COMPLETED")
                .orderDate(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("orden {} creada con exito, total: {}", savedOrder.getId(), savedOrder.getTotalAmount());

        webClientBuilder.build().delete()
                .uri("http://localhost:8092/api/v1/cart/" + request.userId())
                .retrieve()
                .bodyToMono(Void.class)
                .block();

        log.info("carrito del usuario {} vaciado luego de crear la orden", request.userId());
        return savedOrder;
    }

    public List<Order> getOrdersByUser(Long userId) {
        log.info("buscando ordenes del usuario: {}", userId);
        return orderRepository.findByUserId(userId);
    }

    public Order getOrderById(Long orderId) {
        log.info("buscando orden con id: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
    }
}