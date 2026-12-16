package com.nimbleways.springboilerplate.services.implementations.product;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.ProductType;

import lombok.extern.slf4j.Slf4j;

/**
 * Finds the {@link ProductOrderHandler} for a product type.
 * Supporting a new product type only requires adding a new handler bean.
 */
@Slf4j
@Component
public class ProductOrderHandlerRegistry {

    private final Map<ProductType, ProductOrderHandler> handlersByType = new EnumMap<>(ProductType.class);

    public ProductOrderHandlerRegistry(List<ProductOrderHandler> handlers) {
        for (ProductOrderHandler handler : handlers) {
            ProductOrderHandler previous = handlersByType.put(handler.supportedType(), handler);
            if (previous != null) {
                throw new IllegalStateException("Several handlers registered for product type " + handler.supportedType());
            }
        }
    }

    public ProductOrderHandler forType(ProductType type) {
        ProductOrderHandler handler = handlersByType.get(type);
        if (handler == null) {
            log.error("No handler registered for product type {}", type);
            throw new IllegalStateException("No handler registered for product type " + type);
        }
        return handler;
    }
}
