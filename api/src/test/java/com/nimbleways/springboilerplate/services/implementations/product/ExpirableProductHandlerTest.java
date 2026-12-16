package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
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
import com.nimbleways.springboilerplate.utils.StaticLogbackAppender;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import ch.qos.logback.classic.Level;

@UnitTest
@ExtendWith(MockitoExtension.class)
class ExpirableProductHandlerTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ExpirableProductHandler handler;

    @Test
    void supportsExpirableProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.EXPIRABLE);
    }

    @Test
    void takesOneUnitFromStockWhenAvailableAndNotExpired() {
        Product product = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isEqualTo(29);
        verifyNoInteractions(notificationService);
    }

    @Test
    void becomesUnavailableWhenExpired() {
        LocalDate expiryDate = TODAY.minusDays(2);
        Product product = expirableProduct("Milk", 6, 90, expiryDate);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendExpirationNotification("Milk", expiryDate);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void becomesUnavailableOnExpiryDate() {
        Product product = expirableProduct("Milk", 6, 90, TODAY);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendExpirationNotification("Milk", TODAY);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void notifiesExpirationWhenOutOfStockEvenIfNotExpired() {
        LocalDate expiryDate = TODAY.plusDays(26);
        Product product = expirableProduct("Butter", 0, 15, expiryDate);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendExpirationNotification("Butter", expiryDate);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void logsAWarningWhenProductBecomesUnavailable() {
        StaticLogbackAppender.clearEvents();

        handler.handle(expirableProduct("Milk", 6, 90, TODAY.minusDays(2)), TODAY);

        assertThat(StaticLogbackAppender.getEvents()).anySatisfy(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.WARN);
            assertThat(event.getFormattedMessage()).contains("Milk");
        });
    }
}
