package com.nimbleways.springboilerplate.entities;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@UnitTest
class ProductTest {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 15);

    @Nested
    class Stock {

        @Test
        void isInStockWhenAtLeastOneUnitIsAvailable() {
            assertThat(normalProduct("Cable", 1, 0).isInStock()).isTrue();
        }

        @Test
        void isNotInStockWhenNoUnitIsAvailable() {
            assertThat(normalProduct("Cable", 0, 0).isInStock()).isFalse();
        }

        @Test
        void removeOneUnitFromStockDecrementsAvailableUnits() {
            Product product = normalProduct("Cable", 3, 0);

            product.removeOneUnitFromStock();

            assertThat(product.getAvailable()).isEqualTo(2);
        }

        @Test
        void markAsOutOfStockSetsAvailableUnitsToZero() {
            Product product = normalProduct("Cable", 3, 0);

            product.markAsOutOfStock();

            assertThat(product.getAvailable()).isZero();
        }

        @Test
        void hasLeadTimeOnlyWhenItIsPositive() {
            assertThat(normalProduct("Cable", 0, 1).hasLeadTime()).isTrue();
            assertThat(normalProduct("Cable", 0, 0).hasLeadTime()).isFalse();
        }
    }

    @Nested
    class Season {

        private final Product product = seasonalProduct("Watermelon", 10, 5, TODAY.minusDays(1), TODAY.plusDays(1));

        @Test
        void isInSeasonStrictlyBetweenStartAndEndDates() {
            assertThat(product.isInSeasonOn(TODAY)).isTrue();
        }

        @Test
        void isNotInSeasonOnStartAndEndDates() {
            assertThat(product.isInSeasonOn(TODAY.minusDays(1))).isFalse();
            assertThat(product.isInSeasonOn(TODAY.plusDays(1))).isFalse();
        }

        @Test
        void isNotInSeasonOutsideOfIt() {
            assertThat(product.isInSeasonOn(TODAY.minusDays(2))).isFalse();
            assertThat(product.isInSeasonOn(TODAY.plusDays(2))).isFalse();
        }

        @Test
        void seasonIsUpcomingOnlyBeforeItsStartDate() {
            assertThat(product.isSeasonUpcomingOn(TODAY.minusDays(2))).isTrue();
            assertThat(product.isSeasonUpcomingOn(TODAY.minusDays(1))).isFalse();
            assertThat(product.isSeasonUpcomingOn(TODAY)).isFalse();
        }

        @Test
        void wouldBeRestockedAfterSeasonEndWhenLeadTimeGoesBeyondEndDate() {
            Product seasonEndsInFiveDays = seasonalProduct("Grapes", 0, 5, TODAY.minusDays(10), TODAY.plusDays(4));

            assertThat(seasonEndsInFiveDays.wouldBeRestockedAfterSeasonEnd(TODAY)).isTrue();
        }

        @Test
        void wouldNotBeRestockedAfterSeasonEndWhenRestockArrivesOnEndDate() {
            Product seasonEndsInFiveDays = seasonalProduct("Grapes", 0, 5, TODAY.minusDays(10), TODAY.plusDays(5));

            assertThat(seasonEndsInFiveDays.wouldBeRestockedAfterSeasonEnd(TODAY)).isFalse();
        }
    }

    @Nested
    class Expiration {

        @Test
        void isNotExpiredBeforeExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY.plusDays(1)).isExpiredOn(TODAY)).isFalse();
        }

        @Test
        void isExpiredOnExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY).isExpiredOn(TODAY)).isTrue();
        }

        @Test
        void isExpiredAfterExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY.minusDays(1)).isExpiredOn(TODAY)).isTrue();
        }
    }
}
