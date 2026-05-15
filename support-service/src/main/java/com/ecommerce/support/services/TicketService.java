package com.ecommerce.support.services;
import com.ecommerce.support.dto.TicketRequestDTO;
import com.ecommerce.support.dto.TicketResponseDTO;
import com.ecommerce.support.entity.Ticket;
import com.ecommerce.support.exceptions.ResourceNotFoundException;
import com.ecommerce.support.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final WebClient.Builder webClientBuilder;
    private final String CATALOG_URL = "http://localhost:8089/api/v1/catalog/products/";
    public TicketResponseDTO createTicket(TicketRequestDTO requestDTO) {
        log.info("=============creando ticket para el cliente: {}=================", requestDTO.getCustomerEmail());
        Boolean productExists = webClientBuilder.build().get()
                .uri(CATALOG_URL + requestDTO.getProductId())
                .exchangeToMono(response -> {
                    if (response.statusCode().equals(HttpStatus.OK)) return Mono.just(true);
                    if (response.statusCode().equals(HttpStatus.NOT_FOUND)) return Mono.just(false);
                    return response.createException().flatMap(Mono::error);
                })
                .block();
        if (Boolean.FALSE.equals(productExists)) {
            log.error("============producto {} no existe en el catalogo================", requestDTO.getProductId());
            throw new ResourceNotFoundException("Producto ID " + requestDTO.getProductId() + " no existe");
        }
        Ticket ticket = new Ticket();
        BeanUtils.copyProperties(requestDTO, ticket);
        ticket.setStatus("ABIERTO");
        ticket.setCreatedAt(LocalDateTime.now());
        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("===================ticket creado con id: {} para el producto: {}==================", savedTicket.getId(), savedTicket.getProductId());
        return mapToResponseDTO(savedTicket);
    }
    public List<TicketResponseDTO> getTicketsByEmail(String email) {
        log.info("=======================buscando tickets del cliente: {}===================", email);
        return ticketRepository.findByCustomerEmail(email).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    private TicketResponseDTO mapToResponseDTO(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO();
        BeanUtils.copyProperties(ticket, dto);
        return dto;
    }
}