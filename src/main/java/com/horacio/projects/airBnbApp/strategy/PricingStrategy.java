package com.horacio.projects.airBnbApp.strategy;

import com.horacio.projects.airBnbApp.entity.Inventory;
import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
