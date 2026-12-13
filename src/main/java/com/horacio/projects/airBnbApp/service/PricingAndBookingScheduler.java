package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.entity.Inventory;
import com.horacio.projects.airBnbApp.repository.InventoryRepository;
import com.horacio.projects.airBnbApp.strategy.PricingService;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingAndBookingScheduler {

    private final InventoryRepository inventoryRepository;
    private final PricingService pricingService;
    private final BookingService bookingService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void updateDynamicPrices() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusYears(1);
        List<Inventory> inventories = inventoryRepository.findByDateBetween(today, endDate);
        for (Inventory inventory : inventories) {
            inventory.setPrice(pricingService.calculateDynamicPricing(inventory));
        }
        if (!inventories.isEmpty()) {
            inventoryRepository.saveAll(inventories);
            log.info("Updated dynamic prices for {} inventory entries", inventories.size());
        }
    }

    @Scheduled(fixedDelay = 300000)
    public void cleanupExpiredBookings() {
        int expired = bookingService.expireUnpaidBookings();
        if (expired > 0) {
            log.info("Scheduled cleanup expired {} unpaid bookings", expired);
        }
    }
}
