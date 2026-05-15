package com.ecommerce.shipping.controller;

import com.ecommerce.shipping.dto.ShipmentRequestDTO;
import com.ecommerce.shipping.dto.ShipmentResponseDTO;
import com.ecommerce.shipping.services.ShippingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;

    @PostMapping("/dispatch")
    public ResponseEntity<ShipmentResponseDTO> createShipment(@Valid @RequestBody ShipmentRequestDTO requestDTO) {
        ShipmentResponseDTO response = shippingService.createShipment(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ShipmentResponseDTO> trackShipment(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(shippingService.getShipmentByTracking(trackingNumber));
    }
}