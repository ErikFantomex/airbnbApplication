package com.horacio.projects.airBnbApp.strategy;

import com.horacio.projects.airBnbApp.entity.Inventory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    public BigDecimal calculateDynamicPricing(Inventory inventory) {
        PricingStrategy strategy = new BasePricingStrategy();
        strategy = new SurgePricingStrategy(strategy);
        strategy = new OccupancyPricingStrategy(strategy);
        strategy = new UrgencyPricingStrategy(strategy);
        return strategy.calculatePrice(inventory).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalPrice(List<Inventory> inventoryList) {
        return inventoryList.stream()
                .map(this::calculateDynamicPricing)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
