package com.nimbleways.springboilerplate.services.implementations.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@UnitTest
class ProductOrderHandlerRegistryTest {

    private final NotificationService notificationService = new NotificationService();
    private final NormalProductHandler normalHandler = new NormalProductHandler(notificationService);
    private final SeasonalProductHandler seasonalHandler = new SeasonalProductHandler(notificationService);
    private final ExpirableProductHandler expirableHandler = new ExpirableProductHandler(notificationService);

    @Test
    void returnsTheHandlerOfEachProductType() {
        ProductOrderHandlerRegistry registry = new ProductOrderHandlerRegistry(
                List.of(normalHandler, seasonalHandler, expirableHandler));

        assertThat(registry.forType(ProductType.NORMAL)).isSameAs(normalHandler);
        assertThat(registry.forType(ProductType.SEASONAL)).isSameAs(seasonalHandler);
        assertThat(registry.forType(ProductType.EXPIRABLE)).isSameAs(expirableHandler);
    }

    @Test
    void failsWhenNoHandlerSupportsTheProductType() {
        ProductOrderHandlerRegistry registry = new ProductOrderHandlerRegistry(List.of(normalHandler));

        assertThatThrownBy(() -> registry.forType(ProductType.SEASONAL))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SEASONAL");
    }

    @Test
    void refusesTwoHandlersForTheSameProductType() {
        List<ProductOrderHandler> handlers = List.of(normalHandler, new NormalProductHandler(notificationService));

        assertThatThrownBy(() -> new ProductOrderHandlerRegistry(handlers))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("NORMAL");
    }
}
