package com.househunt.service;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Smart recipient routing: resolves who should receive a property-related
 * notification (owner + assigned agent), de-duplicated so a landlord who is
 * also the agent is not notified twice.
 */
@Service
@RequiredArgsConstructor
public class WhatsAppRecipientRouter {

    private final PropertyRepository propertyRepository;
    private final PropertyAgentRepository propertyAgentRepository;

    /**
     * User ids of the property owner and the active assigned agent (if any).
     */
    public Set<Long> propertyStakeholders(Long propertyId) {
        Set<Long> recipients = new LinkedHashSet<>();
        Property property = propertyRepository.findById(propertyId).orElse(null);
        if (property == null)
            return recipients;
        if (property.getLandlord() != null)
            recipients.add(property.getLandlord().getId());
        propertyAgentRepository.findActiveByPropertyId(propertyId).ifPresent(pa -> {
            if (pa.getAgent() != null && pa.getAgent().getUser() != null)
                recipients.add(pa.getAgent().getUser().getId());
        });
        return recipients;
    }

    public Long ownerId(Long propertyId) {
        return propertyRepository.findById(propertyId)
                .map(p -> p.getLandlord() != null ? p.getLandlord().getId() : null)
                .orElse(null);
    }

    public Long agentUserId(Long propertyId) {
        PropertyAgent pa = propertyAgentRepository.findActiveByPropertyId(propertyId).orElse(null);
        if (pa != null && pa.getAgent() != null && pa.getAgent().getUser() != null)
            return pa.getAgent().getUser().getId();
        return null;
    }
}