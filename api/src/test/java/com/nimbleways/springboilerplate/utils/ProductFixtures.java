package com.nimbleways.springboilerplate.utils;

import java.time.LocalDate;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;

public final class ProductFixtures {

    private ProductFixtures() {
    }

    public static Product normalProduct(String name, int available, int leadTime) {
        return new Product(null, leadTime, available, ProductType.NORMAL, name, null, null, null);
    }

    public static Product seasonalProduct(String name, int available, int leadTime,
            LocalDate seasonStartDate, LocalDate seasonEndDate) {
        return new Product(null, leadTime, available, ProductType.SEASONAL, name, null, seasonStartDate, seasonEndDate);
    }

    public static Product expirableProduct(String name, int available, int leadTime, LocalDate expiryDate) {
        return new Product(null, leadTime, available, ProductType.EXPIRABLE, name, expiryDate, null, null);
    }
}
