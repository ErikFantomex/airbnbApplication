package com.horacio.projects.airBnbApp.strategy;

import com.horacio.projects.airBnbApp.entity.Inventory;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy {
    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        if (inventory.getTotalCount() > 0) {
            double occupancyRate = (double) inventory.getBookedCount() / inventory.getTotalCount();
            if (occupancyRate > 0.8) {
                price = price.multiply(BigDecimal.valueOf(1.2));
            }
        }
        return price;
    }
}
