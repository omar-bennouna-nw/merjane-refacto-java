package com.nimbleways.springboilerplate.entities;

import lombok.*;

import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "lead_time")
    private Integer leadTime;

    @Column(name = "available")
    private Integer available;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ProductType type;

    @Column(name = "name")
    private String name;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;

    public boolean isInStock() {
        return available > 0;
    }

    public void removeOneUnitFromStock() {
        available = available - 1;
    }

    public void markAsOutOfStock() {
        available = 0;
    }

    public boolean hasLeadTime() {
        return leadTime > 0;
    }

    /**
     * The season bounds are exclusive: on the start date and on the end date
     * the product is not considered in season.
     */
    public boolean isInSeasonOn(LocalDate date) {
        return date.isAfter(seasonStartDate) && date.isBefore(seasonEndDate);
    }

    public boolean isSeasonUpcomingOn(LocalDate date) {
        return seasonStartDate.isAfter(date);
    }

    public boolean wouldBeRestockedAfterSeasonEnd(LocalDate orderDate) {
        return orderDate.plusDays(leadTime).isAfter(seasonEndDate);
    }

    /**
     * A product is considered expired on its expiry date itself.
     */
    public boolean isExpiredOn(LocalDate date) {
        return !expiryDate.isAfter(date);
    }
}
