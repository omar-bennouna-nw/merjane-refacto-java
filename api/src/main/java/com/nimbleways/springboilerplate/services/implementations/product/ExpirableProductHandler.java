package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * EXPIRABLE products: sold while in stock and not expired.
 * Otherwise the customer is notified of the expiration and the product becomes unavailable.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpirableProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInStock() && !product.isExpiredOn(orderDate)) {
            product.removeOneUnitFromStock();
            log.debug("Product {} sold, {} unit(s) left", product.getName(), product.getAvailable());
        } else {
            log.warn("Product {} unavailable (stock {}, expiry date {}), notifying expiration",
                    product.getName(), product.getAvailable(), product.getExpiryDate());
            notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
            product.markAsOutOfStock();
        }
    }
}
