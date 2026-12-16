package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * SEASONAL products: sold while in season and in stock. Otherwise:
 * <ul>
 *     <li>if replenishment would arrive after the end of the season, the product becomes unavailable;</li>
 *     <li>if the season has not started yet, the customer is told it is out of stock;</li>
 *     <li>otherwise the customer is told the replenishment delay.</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeasonalProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInSeasonOn(orderDate) && product.isInStock()) {
            product.removeOneUnitFromStock();
            log.debug("Product {} sold, {} unit(s) left", product.getName(), product.getAvailable());
        } else if (product.wouldBeRestockedAfterSeasonEnd(orderDate)) {
            log.warn("Product {} unavailable: a {} day(s) restock would arrive after the season ends on {}",
                    product.getName(), product.getLeadTime(), product.getSeasonEndDate());
            notificationService.sendOutOfStockNotification(product.getName());
            product.markAsOutOfStock();
        } else if (product.isSeasonUpcomingOn(orderDate)) {
            log.info("Product {} season starts on {}, notifying out of stock", product.getName(), product.getSeasonStartDate());
            notificationService.sendOutOfStockNotification(product.getName());
        } else {
            log.info("Product {} out of stock, notifying a {} day(s) delay", product.getName(), product.getLeadTime());
            notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
        }
    }
}
