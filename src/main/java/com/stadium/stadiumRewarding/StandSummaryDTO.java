package com.stadium.stadiumRewarding;

import java.math.BigDecimal;

public class StandSummaryDTO {

    private String name;
    private Integer availableSeats;
    private BigDecimal discountPrice;
    private long preferredCount;
    private BigDecimal estimatedEarnings;

    public StandSummaryDTO(
            String name,
            Integer availableSeats,
            BigDecimal discountPrice,
            long preferredCount,
            BigDecimal estimatedEarnings) {
        this.name = name;
        this.availableSeats = availableSeats;
        this.discountPrice = discountPrice;
        this.preferredCount = preferredCount;
        this.estimatedEarnings = estimatedEarnings;
    }

    public String getName() {
        return name;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public BigDecimal getDiscountPrice() {
        return discountPrice;
    }

    public long getPreferredCount() {
        return preferredCount;
    }

    public BigDecimal getEstimatedEarnings() {
        return estimatedEarnings;
    }
}