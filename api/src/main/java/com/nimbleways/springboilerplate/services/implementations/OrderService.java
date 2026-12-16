package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderHandlerRegistry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductOrderHandlerRegistry productOrderHandlers;
    private final Clock clock;

    @Transactional
    public Order processOrder(Long orderId) {
        log.info("Processing order {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        LocalDate orderDate = LocalDate.now(clock);
        log.debug("Order {} contains {} product(s), processed on {}", orderId, order.getItems().size(), orderDate);

        for (Product product : order.getItems()) {
            log.debug("Handling product {} of type {}", product.getId(), product.getType());
            productOrderHandlers.forType(product.getType()).handle(product, orderDate);
            productRepository.save(product);
        }
        log.info("Order {} processed", orderId);
        return order;
    }
}
