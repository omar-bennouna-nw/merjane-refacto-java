package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@UnitTest
@ExtendWith(MockitoExtension.class)
class SeasonalProductHandlerTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SeasonalProductHandler handler;

    @Test
    void supportsSeasonalProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.SEASONAL);
    }

    @Test
    void takesOneUnitFromStockWhenInSeasonAndAvailable() {
        Product product = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isEqualTo(29);
        verifyNoInteractions(notificationService);
    }

    @Test
    void notifiesDelayWhenInSeasonOutOfStockAndRestockArrivesBeforeSeasonEnd() {
        Product product = seasonalProduct("Watermelon", 0, 15, TODAY.minusDays(2), TODAY.plusDays(58));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendDelayNotification(15, "Watermelon");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void notifiesDelayWhenRestockArrivesExactlyOnSeasonEnd() {
        Product product = seasonalProduct("Watermelon", 0, 15, TODAY.minusDays(2), TODAY.plusDays(15));

        handler.handle(product, TODAY);

        verify(notificationService).sendDelayNotification(15, "Watermelon");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void becomesUnavailableWhenOutOfStockAndRestockArrivesAfterSeasonEnd() {
        Product product = seasonalProduct("Watermelon", 0, 15, TODAY.minusDays(2), TODAY.plusDays(14));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendOutOfStockNotification("Watermelon");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void becomesUnavailableWhenSeasonIsOver() {
        Product product = seasonalProduct("Watermelon", 12, 15, TODAY.minusDays(60), TODAY.minusDays(1));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendOutOfStockNotification("Watermelon");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void notifiesOutOfStockAndKeepsStockWhenSeasonHasNotStarted() {
        Product product = seasonalProduct("Grapes", 30, 15, TODAY.plusDays(180), TODAY.plusDays(240));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isEqualTo(30);
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void becomesUnavailableWhenSeasonHasNotStartedAndRestockArrivesAfterSeasonEnd() {
        Product product = seasonalProduct("Grapes", 30, 90, TODAY.plusDays(10), TODAY.plusDays(40));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void notifiesDelayInsteadOfSellingOnSeasonStartDate() {
        Product product = seasonalProduct("Watermelon", 30, 15, TODAY, TODAY.plusDays(58));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isEqualTo(30);
        verify(notificationService).sendDelayNotification(15, "Watermelon");
        verifyNoMoreInteractions(notificationService);
    }
}
