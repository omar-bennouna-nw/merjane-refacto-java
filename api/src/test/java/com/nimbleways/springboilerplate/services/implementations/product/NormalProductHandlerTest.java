package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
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
class NormalProductHandlerTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NormalProductHandler handler;

    @Test
    void supportsNormalProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.NORMAL);
    }

    @Test
    void takesOneUnitFromStockWhenAvailable() {
        Product product = normalProduct("USB Cable", 30, 15);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isEqualTo(29);
        verifyNoInteractions(notificationService);
    }

    @Test
    void notifiesDelayWhenOutOfStockWithLeadTime() {
        Product product = normalProduct("USB Dongle", 0, 10);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        assertThat(product.getLeadTime()).isEqualTo(10);
        verify(notificationService).sendDelayNotification(10, "USB Dongle");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void doesNothingWhenOutOfStockWithoutLeadTime() {
        Product product = normalProduct("USB Dongle", 0, 0);

        handler.handle(product, TODAY);

        assertThat(product.getAvailable()).isZero();
        verifyNoInteractions(notificationService);
    }
}
