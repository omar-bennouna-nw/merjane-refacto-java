package com.nimbleways.springboilerplate.services.implementations;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderHandler;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderHandlerRegistry;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@UnitTest
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductOrderHandlerRegistry handlerRegistry;
    @Mock
    private ProductOrderHandler normalHandler;
    @Mock
    private ProductOrderHandler expirableHandler;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, productRepository, handlerRegistry, CLOCK);
    }

    @Test
    void handlesEachProductWithTheHandlerOfItsTypeThenSavesIt() {
        Product cable = normalProduct("USB Cable", 30, 15);
        Product butter = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));
        Order order = new Order(1L, new LinkedHashSet<>(List.of(cable, butter)));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(handlerRegistry.forType(ProductType.NORMAL)).thenReturn(normalHandler);
        when(handlerRegistry.forType(ProductType.EXPIRABLE)).thenReturn(expirableHandler);

        Order processedOrder = orderService.processOrder(1L);

        assertThat(processedOrder).isSameAs(order);
        InOrder inOrder = inOrder(normalHandler, expirableHandler, productRepository);
        inOrder.verify(normalHandler).handle(cable, TODAY);
        inOrder.verify(productRepository).save(cable);
        inOrder.verify(expirableHandler).handle(butter, TODAY);
        inOrder.verify(productRepository).save(butter);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void doesNothingForAnOrderWithoutItems() {
        Order order = new Order(1L, new LinkedHashSet<>());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order processedOrder = orderService.processOrder(1L);

        assertThat(processedOrder).isSameAs(order);
        verifyNoInteractions(handlerRegistry, productRepository);
    }

    @Test
    void failsWhenOrderDoesNotExist() {
        when(orderRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.processOrder(42L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order 42 not found");
        verifyNoInteractions(handlerRegistry, productRepository);
    }
}
