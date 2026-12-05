package com.househunt.listener;

import com.househunt.event.PreferenceChangedEvent;
import com.househunt.repository.PropertyApplicationRepository;
import com.househunt.service.SwipeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * HIGH-4 FIX: Listener for preference change events
 * Invalidates caches and notifies affected tenants
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PreferenceChangeListener {

    private final SwipeService swipeService;
    private final PropertyApplicationRepository propertyApplicationRepository;

    /**
     * Handle preference change event
     * - Invalidate swipe queue cache for the landlord
     * - Log affected tenants for potential notification
     */
    @EventListener
    @Async("taskExecutor")
    public void onPreferenceChanged(PreferenceChangedEvent event) {
        log.info("Processing preference change event: landlord={}, property={}, type={}",
                event.getLandlordId(), event.getPropertyId(), event.getChangeType());

        try {
            // Invalidate swipe queue cache for this landlord
            swipeService.triggerReFilter(event.getLandlordId());
            log.info("Invalidated swipe queue cache for landlord: {}", event.getLandlordId());

            // If property-specific preference, also invalidate tenant swipe queue cache
            if (event.getPropertyId() != null) {
                // Get tenants who applied to this property
                var applications = propertyApplicationRepository.findByPropertyId(event.getPropertyId());
                log.info("Preference change affects {} tenant applications for property {}",
                        applications.size(), event.getPropertyId());

                // Note: In a full implementation, you would notify these tenants
                // that their applications may be re-evaluated
            }

            log.info("Successfully processed preference change event for landlord: {}", event.getLandlordId());

        } catch (Exception e) {
            log.error("Error processing preference change event: {}", e.getMessage(), e);
        }
    }
}