package com.ecommerce.cart.services;

import com.ecommerce.cart.dto.CartItemRequest;
import com.ecommerce.cart.dto.CartItemResponse;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.ProductDTO;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.exceptions.ResourceNotFoundException;
import com.ecommerce.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final WebClient.Builder webClientBuilder;

    @Transactional(readOnly = true)
    public CartResponse getCartByUserId(Long userId) {
        log.info("buscando carrito del usuario: {}", userId);
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrito no encontrado para el usuario: " + userId));
        log.info("==============carrito encontrado con {} items===========", cart.getItems().size());
        return mapToCartResponse(cart);
    }

    @Transactional
    public CartResponse addItemToCart(Long userId, CartItemRequest request) {
        log.info("==========agregando producto {} al carrito del usuario {}========", request.productId(), userId);

        ProductDTO product = webClientBuilder.build().get()
                .uri("http://localhost:8089/api/v1/catalog/products/" + request.productId())
                .retrieve()
                .bodyToMono(ProductDTO.class)
                .block();

        if (product == null) {
            log.error("=========no se encontro el producto {} en el catalogo===========", request.productId());
            throw new ResourceNotFoundException("Producto no encontrado en el catálogo");
        }

        BigDecimal realUnitPrice = BigDecimal.valueOf(product.getPrice());

        Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> {
            log.info("================no existe carrito para el usuario {}, creando uno nuevo============", userId);
            Cart newCart = new Cart();
            newCart.setUserId(userId);
            return newCart;
        });

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.productId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.quantity());
            item.setUnitPrice(realUnitPrice);
            log.info("===============producto ya existia en el carrito, cantidad actualizada=============");
        } else {
            CartItem newItem = CartItem.builder()
                    .productId(request.productId())
                    .quantity(request.quantity())
                    .unitPrice(realUnitPrice)
                    .build();
            cart.getItems().add(newItem);
            log.info("==================producto nuevo agregado al carrito=============");
        }

        Cart savedCart = cartRepository.save(cart);
        log.info("===============carrito guardado correctamente para el usuario {}==============", userId);
        return mapToCartResponse(savedCart);
    }

    @Transactional
    public void clearCart(Long userId) {
        log.info("==============vaciando carrito del usuario: {}==============", userId);
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("=============Carrito no encontrado para el usuario: " + userId));
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("carrito del usuario {} vaciado con exito", userId);
    }

    private CartResponse mapToCartResponse(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        var itemResponses = cart.getItems().stream().map(item -> {
            BigDecimal subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartItemResponse(item.getProductId(), item.getQuantity(), item.getUnitPrice(), subTotal);
        }).toList();

        for (CartItemResponse itemResponse : itemResponses) {
            total = total.add(itemResponse.subTotal());
        }

        return new CartResponse(cart.getId(), cart.getUserId(), itemResponses, total);
    }
}