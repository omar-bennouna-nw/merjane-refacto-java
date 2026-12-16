package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;

/**
 * Applies the availability rules of one product type when a unit of that product is ordered:
 * either a unit is taken from stock, or the customer is notified why it cannot be.
 */
public interface ProductOrderHandler {

    ProductType supportedType();

    void handle(Product product, LocalDate orderDate);
}
