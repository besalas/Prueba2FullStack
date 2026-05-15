package com.ecommerce.catalog.services;

import com.ecommerce.catalog.dto.ProductRequestDTO;
import com.ecommerce.catalog.dto.ProductResponseDTO;
import com.ecommerce.catalog.entity.Product;
import com.ecommerce.catalog.exceptions.ResourceNotFoundException;
import com.ecommerce.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;

    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        log.info("creando producto nuevo: {}", requestDTO.getName());
        Product product = new Product();
        BeanUtils.copyProperties(requestDTO, product);
        Product savedProduct = productRepository.save(product);
        log.info("=====================producto guardado con id: {}========================", savedProduct.getId());
        return mapToResponseDTO(savedProduct);
    }

    public ProductResponseDTO getProductById(Long id) {
        log.info("======================buscando producto con id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con el ID: " + id));
        return mapToResponseDTO(product);
    }

    public List<ProductResponseDTO> getAllProducts() {
        log.info("===================obteniendo todos los productos del catalogo=====================");
        return productRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        BeanUtils.copyProperties(product, dto);
        return dto;
    }
}