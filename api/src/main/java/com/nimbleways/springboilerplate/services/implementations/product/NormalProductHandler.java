package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * NORMAL products: sold while in stock, otherwise the customer is told the replenishment delay.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NormalProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.NORMAL;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInStock()) {
            product.removeOneUnitFromStock();
            log.debug("Product {} sold, {} unit(s) left", product.getName(), product.getAvailable());
        } else if (product.hasLeadTime()) {
            log.info("Product {} out of stock, notifying a {} day(s) delay", product.getName(), product.getLeadTime());
            notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
        } else {
            log.warn("Product {} out of stock with no lead time, no notification sent", product.getName());
        }
    }
}
