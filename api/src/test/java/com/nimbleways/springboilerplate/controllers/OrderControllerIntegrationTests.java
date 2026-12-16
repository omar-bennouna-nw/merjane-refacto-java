package com.nimbleways.springboilerplate.controllers;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTests {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);

    @TestConfiguration
    static class FixedClockConfiguration {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).plusHours(10).toInstant(), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void processesEveryProductOfTheOrderAccordingToItsType() throws Exception {
        Product usbCable = normalProduct("USB Cable", 30, 15);
        Product usbDongle = normalProduct("USB Dongle", 0, 10);
        Product butter = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));
        Product milk = expirableProduct("Milk", 6, 90, TODAY.minusDays(2));
        Product watermelon = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));
        Product grapes = seasonalProduct("Grapes", 30, 15, TODAY.plusDays(180), TODAY.plusDays(240));
        Order order = saveOrderOf(usbCable, usbDongle, butter, milk, watermelon, grapes);

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        assertThat(availableUnitsOf(usbCable)).isEqualTo(29);
        assertThat(availableUnitsOf(usbDongle)).isZero();
        assertThat(availableUnitsOf(butter)).isEqualTo(29);
        assertThat(availableUnitsOf(milk)).isZero();
        assertThat(availableUnitsOf(watermelon)).isEqualTo(29);
        assertThat(availableUnitsOf(grapes)).isEqualTo(30);
        verify(notificationService).sendDelayNotification(10, "USB Dongle");
        verify(notificationService).sendExpirationNotification("Milk", TODAY.minusDays(2));
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void makesSeasonalProductUnavailableWhenRestockWouldArriveAfterSeasonEnd() throws Exception {
        Product strawberries = seasonalProduct("Strawberries", 0, 30, TODAY.minusDays(10), TODAY.plusDays(20));
        Order order = saveOrderOf(strawberries);

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId()))
                .andExpect(status().isOk());

        assertThat(availableUnitsOf(strawberries)).isZero();
        verify(notificationService).sendOutOfStockNotification("Strawberries");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void returnsNotFoundForAnUnknownOrder() throws Exception {
        mockMvc.perform(post("/orders/{orderId}/processOrder", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order " + Long.MAX_VALUE + " not found"));

        verifyNoInteractions(notificationService);
    }

    private Order saveOrderOf(Product... products) {
        List<Product> savedProducts = productRepository.saveAll(List.of(products));
        Order order = new Order();
        order.setItems(new HashSet<>(savedProducts));
        return orderRepository.save(order);
    }

    private int availableUnitsOf(Product product) {
        return productRepository.findById(product.getId()).orElseThrow().getAvailable();
    }
}
