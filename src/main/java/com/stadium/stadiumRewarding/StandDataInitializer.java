
package com.stadium.stadiumRewarding;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StandDataInitializer implements CommandLineRunner {

    private final StandRepository standRepository;

    public StandDataInitializer(StandRepository standRepository) {
        this.standRepository = standRepository;
    }

    @Override
    public void run(String... args) {

        List<Stand> stands = List.of(
            createStand("East", 3, "10.00"),
            createStand("West", 3, "5.00"),
            createStand("South", 5, "2.00"),
            createStand("North", 5, "2.00")
        );

        for (Stand stand : stands) {
            boolean exists = standRepository
                    .findByStandName(stand.getStandName())
                    .isPresent();

            if (!exists) {
                standRepository.save(stand);
            }
        }

        System.out.println("Stand initialization completed.");
    }

    private Stand createStand(
            String name, int availableSeats, String discountPrice) {

        Stand stand = new Stand();
        stand.setStandName(name);
        stand.setAvailableSeats(availableSeats);
        stand.setDiscountPrice(new BigDecimal(discountPrice));

        return stand;
    }
}
