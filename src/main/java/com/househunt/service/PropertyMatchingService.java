package com.househunt.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.matching.*;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.*;
import com.househunt.model.enums.PropertyLikeStatus;
import com.househunt.model.enums.PropertyMatchStatus;
import com.househunt.model.enums.SwipeDirection;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dedicated swipe-to-match engine for the rental discovery feature.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Serve the renter discovery feed with location/price/spec filters.</li>
 *   <li>Record likes / skips / undo and persist swipe history.</li>
 *   <li>Evaluate a renter against a property's saved, per-property criteria.</li>
 *   <li>Create a match only when every enabled <em>mandatory</em> criterion is
 *       satisfied (never on optional failures, never on profile attributes).</li>
 *   <li>Emit in-app notifications to both parties.</li>
 * </ul>
 *
 * <p>Matching is transactional and idempotent: a given (property, tenant) pair
 * can produce at most one match.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyMatchingService {

    private final PropertyRepository propertyRepository;
    private final PropertyLikeRepository propertyLikeRepository;
    private final PropertyMatchRepository propertyMatchRepository;
    private final PropertyMatchingCriteriaRepository criteriaRepository;
    private final PropertyMatchNotificationRepository notificationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final LandlordProfileRepository landlordProfileRepository;
    private final UserRepository userRepository;
    private final SwipeActionRepository swipeActionRepository;
    private final ObjectMapper objectMapper;
    private final WebSocketNotificationService webSocketNotificationService;
    private final WhatsAppService whatsAppService;

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    // ============================================================
    // DISCOVERY
    // ============================================================

    @Transactional(readOnly = true)
    public List<DiscoverPropertyDto> discover(Long tenantId, DiscoverFilterRequest filter) {
        int page = normalizePage(filter == null ? null : filter.getPage());
        int size = normalizeSize(filter == null ? null : filter.getSize());

        List<Property> candidates = propertyRepository.findAllActiveAndAvailable();

        // Exclude properties the renter already acted on (liked / skipped / matched)
        Set<Long> actedOn = new HashSet<>();
        propertyLikeRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)
                .forEach(l -> actedOn.add(l.getProperty().getId()));
        propertyMatchRepository.findByTenantIdOrderByMatchedAtDesc(tenantId)
                .forEach(m -> actedOn.add(m.getProperty().getId()));

        List<DiscoverPropertyDto> result = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        for (Property p : candidates) {
            if (actedOn.contains(p.getId()))
                continue;
            if (filter != null && !matchesFilter(p, filter))
                continue;
            result.add(toDiscoverDto(p, null, null, names));
        }

        // newest first
        result.sort(Comparator.comparing(DiscoverPropertyDto::getPropertyId).reversed());

        int from = Math.min((page - 1) * size, result.size());
        int to = Math.min(from + size, result.size());
        return result.subList(from, to);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> discoverFilterOptions() {
        List<Property> all = propertyRepository.findAllActiveAndAvailable();
        Set<String> states = new TreeSet<>();
        Set<String> cities = new TreeSet<>();
        Set<String> types = new TreeSet<>();
        for (Property p : all) {
            if (p.getState() != null)
                states.add(p.getState());
            if (p.getCity() != null)
                cities.add(p.getCity());
            if (p.getPropertyType() != null)
                types.add(p.getPropertyType().name());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("states", states);
        out.put("cities", cities);
        out.put("propertyTypes", types);
        return out;
    }

    private boolean matchesFilter(Property p, DiscoverFilterRequest f) {
        if (hasText(f.getState()) && !f.getState().equalsIgnoreCase(p.getState()))
            return false;
        if (hasText(f.getCity()) && !f.getCity().equalsIgnoreCase(p.getCity()))
            return false;
        if (hasText(f.getNeighbourhood()) && !containsAny(p, f.getNeighbourhood()))
            return false;
        if (hasText(f.getArea()) && !containsAny(p, f.getArea()))
            return false;
        if (f.getMinRent() != null && p.getRentAmount() != null && p.getRentAmount().compareTo(f.getMinRent()) < 0)
            return false;
        if (f.getMaxRent() != null && p.getRentAmount() != null && p.getRentAmount().compareTo(f.getMaxRent()) > 0)
            return false;
        if (f.getBedrooms() != null && (p.getBedrooms() == null || p.getBedrooms() < f.getBedrooms()))
            return false;
        if (f.getBathrooms() != null
                && (p.getBathrooms() == null || p.getBathrooms().doubleValue() < f.getBathrooms()))
            return false;
        if (hasText(f.getPropertyType())
                && !f.getPropertyType().equalsIgnoreCase(p.getPropertyType() == null ? null : p.getPropertyType().name()))
            return false;
        if (f.getFurnished() != null && !f.getFurnished().equals(Boolean.TRUE.equals(p.getHasFurnished())))
            return false;
        if (f.getParking() != null && !f.getParking().equals(Boolean.TRUE.equals(p.getHasParking())))
            return false;
        if (f.getAmenities() != null && !f.getAmenities().isEmpty()) {
            List<String> have = parseStringList(p.getAmenities());
            boolean any = f.getAmenities().stream().anyMatch(a -> have.stream().anyMatch(h -> h.equalsIgnoreCase(a)));
            if (!any)
                return false;
        }
        return true;
    }

    private boolean containsAny(Property p, String needle) {
        String n = needle.toLowerCase();
        return (p.getNeighbourhood() != null && p.getNeighbourhood().toLowerCase().contains(n))
                || (p.getAddressLine1() != null && p.getAddressLine1().toLowerCase().contains(n))
                || (p.getAddressLine2() != null && p.getAddressLine2().toLowerCase().contains(n))
                || (p.getCity() != null && p.getCity().toLowerCase().contains(n))
                || (p.getState() != null && p.getState().toLowerCase().contains(n));
    }

    // ============================================================
    // SWIPE ACTIONS
    // ============================================================

    @Transactional
    public SwipeResult like(Long tenantId, Long propertyId) {
        Property property = loadProperty(propertyId);
        User tenant = loadUser(tenantId);
        if (property.getLandlord() != null && property.getLandlord().getId().equals(tenantId)) {
            throw new IllegalArgumentException("You cannot like your own property");
        }

        TenantProfile profile = tenantProfileRepository.findByUserId(tenantId).orElse(null);
        PropertyMatchingCriteria criteria = criteriaRepository.findByPropertyId(propertyId).orElse(null);

        MatchEvaluationResult evaluation = (profile != null && criteria != null)
                ? evaluate(profile, criteria)
                : MatchEvaluationResult.builder()
                        .eligible(false)
                        .notes(criteria == null ? "No matching criteria configured for this property"
                                : "Renter profile incomplete")
                        .build();

        boolean eligible = evaluation.isEligible();

        PropertyLike like = propertyLikeRepository.findByPropertyIdAndTenantId(propertyId, tenantId)
                .orElseGet(() -> PropertyLike.builder().property(property).tenant(tenant).build());
        like.setEligible(eligible);
        like.setEvaluationNote(evaluation.getNotes());
        like.setStatus(eligible ? PropertyLikeStatus.MATCHED : PropertyLikeStatus.INELIGIBLE);
        propertyLikeRepository.save(like);

        recordSwipeHistory(property, tenant, SwipeDirection.RIGHT);

        Long matchId = null;
        String status = eligible ? "MATCHED" : "INELIGIBLE";
        String message = eligible
                ? "It's a match! The property owner has been notified."
                : "Like saved. You did not meet all mandatory requirements for this property.";

        if (eligible) {
            Optional<PropertyMatch> existing = propertyMatchRepository.findByPropertyIdAndTenantId(propertyId, tenantId);
            PropertyMatch match = existing.orElseGet(() -> PropertyMatch.builder()
                    .property(property)
                    .landlord(property.getLandlord())
                    .tenant(tenant)
                    .status(PropertyMatchStatus.MATCHED)
                    .matchedAt(LocalDateTime.now())
                    .evaluationJson(toJson(evaluation))
                    .score(evaluation.getScore())
                    .build());
            if (match.getMatchedAt() == null) {
                match.setMatchedAt(LocalDateTime.now());
            }
            match = propertyMatchRepository.save(match);
            matchId = match.getId();

            if (existing.isEmpty()) {
                notify(tenantId, matchId, propertyId, "NEW_MATCH",
                        "You matched with " + safeTitle(property) + "!");
                if (property.getLandlord() != null) {
                    notify(property.getLandlord().getId(), matchId, propertyId, "NEW_MATCH",
                            displayName(tenant) + " liked your property and matched all requirements.");
                }
                safeWebSocket(tenantId, matchId);
                if (property.getLandlord() != null) {
                    safeWebSocket(property.getLandlord().getId(), matchId);
                }
                safeWhatsApp(tenantId, "You matched with " + safeTitle(property) + "!");
                if (property.getLandlord() != null) {
                    safeWhatsApp(property.getLandlord().getId(),
                            displayName(tenant) + " liked your property and matched all requirements.");
                }
            }
        } else if (property.getLandlord() != null) {
            notify(property.getLandlord().getId(), null, propertyId, "PROPERTY_LIKED",
                    displayName(tenant) + " liked your property (requirements not yet met).");
        }

        return SwipeResult.builder()
                .liked(true)
                .matched(eligible)
                .matchId(matchId)
                .status(status)
                .eligible(eligible)
                .message(message)
                .build();
    }

    @Transactional
    public SwipeResult skip(Long tenantId, Long propertyId) {
        Property property = loadProperty(propertyId);
        User tenant = loadUser(tenantId);
        recordSwipeHistory(property, tenant, SwipeDirection.LEFT);
        // A skip reverses any previous like on this property.
        propertyLikeRepository.deleteByPropertyIdAndTenantId(propertyId, tenantId);
        return SwipeResult.builder()
                .liked(false)
                .matched(false)
                .status("SKIPPED")
                .eligible(null)
                .message("Property skipped.")
                .build();
    }

    @Transactional
    public SwipeResult undo(Long tenantId, Long propertyId) {
        loadProperty(propertyId);
        swipeActionRepository.deleteByPropertyIdAndTenantId(propertyId, tenantId);
        propertyLikeRepository.deleteByPropertyIdAndTenantId(propertyId, tenantId);

        propertyMatchRepository.findByPropertyIdAndTenantId(propertyId, tenantId).ifPresent(m -> {
            // Only auto-remove a match that has not been responded to yet.
            if (m.getRespondedAt() == null && m.getDeclinedAt() == null) {
                notificationRepository.deleteAll(
                        notificationRepository.findByUserIdOrderByCreatedAtDesc(m.getTenant().getId()).stream()
                                .filter(n -> Objects.equals(n.getMatchId(), m.getId()))
                                .collect(Collectors.toList()));
                propertyMatchRepository.delete(m);
            }
        });

        return SwipeResult.builder()
                .liked(false)
                .matched(false)
                .status("UNDONE")
                .message("Last swipe undone.")
                .build();
    }

    private void recordSwipeHistory(Property property, User tenant, SwipeDirection direction) {
        boolean exists = swipeActionRepository
                .existsByPropertyIdAndTenantIdAndSwipeDirection(property.getId(), tenant.getId(), direction);
        if (exists)
            return;
        SwipeAction action = SwipeAction.builder()
                .property(property)
                .landlord(property.getLandlord())
                .tenant(tenant)
                .swipeDirection(direction)
                .build();
        swipeActionRepository.save(action);
    }

    // ============================================================
    // CRITERIA (per property)
    // ============================================================

    @Transactional(readOnly = true)
    public MatchingCriteriaDto getCriteria(Long propertyId) {
        loadProperty(propertyId);
        return criteriaRepository.findByPropertyId(propertyId)
                .map(this::toCriteriaDto)
                .orElseGet(() -> defaultCriteria(propertyId));
    }

    @Transactional
    public MatchingCriteriaDto saveCriteria(Long propertyId, MatchingCriteriaDto dto) {
        Property property = loadProperty(propertyId);
        PropertyMatchingCriteria entity = criteriaRepository.findByPropertyId(propertyId)
                .orElseGet(() -> PropertyMatchingCriteria.builder().property(property).build());
        applyCriteriaDto(entity, dto);
        entity.setProperty(property);
        return toCriteriaDto(criteriaRepository.save(entity));
    }

    private MatchingCriteriaDto defaultCriteria(Long propertyId) {
        return MatchingCriteriaDto.builder()
                .propertyId(propertyId)
                .ageEnabled(false).ageMandatory(false)
                .occupationEnabled(false).occupationMandatory(false)
                .incomeEnabled(false).incomeMandatory(false)
                .employmentVerificationEnabled(false).employmentVerificationMandatory(false)
                .occupantsEnabled(false).occupantsMandatory(false)
                .moveInDateEnabled(false).moveInDateMandatory(false)
                .leaseDurationEnabled(false).leaseDurationMandatory(false)
                .rentalReferencesEnabled(false).rentalReferencesMandatory(false)
                .guarantorEnabled(false).guarantorMandatory(false)
                .petsEnabled(false).petsMandatory(false)
                .smokingEnabled(false).smokingMandatory(false)
                .otherEnabled(false).otherMandatory(false)
                .genderEnabled(false).ethnicityEnabled(false).religionEnabled(false).maritalStatusEnabled(false)
                .build();
    }

    private void applyCriteriaDto(PropertyMatchingCriteria e, MatchingCriteriaDto d) {
        e.setAgeEnabled(d.getAgeEnabled()); e.setAgeMandatory(d.getAgeMandatory());
        e.setAgeMin(d.getAgeMin()); e.setAgeMax(d.getAgeMax());
        e.setOccupationEnabled(d.getOccupationEnabled()); e.setOccupationMandatory(d.getOccupationMandatory());
        e.setOccupationValue(d.getOccupationValue());
        e.setIncomeEnabled(d.getIncomeEnabled()); e.setIncomeMandatory(d.getIncomeMandatory());
        e.setMinMonthlyIncome(d.getMinMonthlyIncome());
        e.setEmploymentVerificationEnabled(d.getEmploymentVerificationEnabled());
        e.setEmploymentVerificationMandatory(d.getEmploymentVerificationMandatory());
        e.setOccupantsEnabled(d.getOccupantsEnabled()); e.setOccupantsMandatory(d.getOccupantsMandatory());
        e.setMaxOccupants(d.getMaxOccupants());
        e.setMoveInDateEnabled(d.getMoveInDateEnabled()); e.setMoveInDateMandatory(d.getMoveInDateMandatory());
        e.setAvailableFrom(d.getAvailableFrom());
        e.setLeaseDurationEnabled(d.getLeaseDurationEnabled()); e.setLeaseDurationMandatory(d.getLeaseDurationMandatory());
        e.setMinLeaseMonths(d.getMinLeaseMonths());
        e.setRentalReferencesEnabled(d.getRentalReferencesEnabled());
        e.setRentalReferencesMandatory(d.getRentalReferencesMandatory());
        e.setMinRentalReferences(d.getMinRentalReferences());
        e.setGuarantorEnabled(d.getGuarantorEnabled()); e.setGuarantorMandatory(d.getGuarantorMandatory());
        e.setPetsEnabled(d.getPetsEnabled()); e.setPetsMandatory(d.getPetsMandatory()); e.setPetsAllowed(d.getPetsAllowed());
        e.setSmokingEnabled(d.getSmokingEnabled()); e.setSmokingMandatory(d.getSmokingMandatory());
        e.setSmokingAllowed(d.getSmokingAllowed());
        e.setOtherEnabled(d.getOtherEnabled()); e.setOtherMandatory(d.getOtherMandatory()); e.setOtherValue(d.getOtherValue());
        e.setGenderEnabled(d.getGenderEnabled()); e.setGenderValue(d.getGenderValue());
        e.setEthnicityEnabled(d.getEthnicityEnabled()); e.setEthnicityValue(d.getEthnicityValue());
        e.setReligionEnabled(d.getReligionEnabled()); e.setReligionValue(d.getReligionValue());
        e.setMaritalStatusEnabled(d.getMaritalStatusEnabled()); e.setMaritalStatusValue(d.getMaritalStatusValue());
    }

    // ============================================================
    // MATCHING ENGINE
    // ============================================================

    /**
     * Evaluate a renter against a property's enabled criteria. Only objective
     * tenancy requirements are considered; profile attributes are ignored.
     */
    public MatchEvaluationResult evaluate(TenantProfile t, PropertyMatchingCriteria c) {
        MatchEvaluationResult r = MatchEvaluationResult.builder().build();

        if (bool(c.getAgeEnabled())) {
            Integer age = t.getAge();
            boolean pass = age != null
                    && (c.getAgeMin() == null || age >= c.getAgeMin())
                    && (c.getAgeMax() == null || age <= c.getAgeMax());
            record(r, "Age", pass, bool(c.getAgeMandatory()));
        }

        if (bool(c.getOccupationEnabled())) {
            String actual = t.getEmploymentType() != null ? t.getEmploymentType().name() : null;
            boolean pass = matchesList(actual, c.getOccupationValue());
            record(r, "Occupation", pass, bool(c.getOccupationMandatory()));
        }

        if (bool(c.getIncomeEnabled())) {
            BigDecimal income = t.getMonthlyIncome();
            boolean pass = income != null
                    && (c.getMinMonthlyIncome() == null || income.compareTo(c.getMinMonthlyIncome()) >= 0);
            record(r, "Monthly income", pass, bool(c.getIncomeMandatory()));
        }

        if (bool(c.getEmploymentVerificationEnabled())) {
            boolean pass = Boolean.TRUE.equals(t.getIncomeVerified());
            record(r, "Employment/income verification", pass, bool(c.getEmploymentVerificationMandatory()));
        }

        if (bool(c.getOccupantsEnabled())) {
            Integer occ = t.getNumOccupants();
            boolean pass = occ != null && (c.getMaxOccupants() == null || occ <= c.getMaxOccupants());
            record(r, "Number of occupants", pass, bool(c.getOccupantsMandatory()));
        }

        if (bool(c.getMoveInDateEnabled())) {
            var pref = t.getPreferredMoveInDate() != null ? t.getPreferredMoveInDate() : t.getMoveInDate();
            boolean pass = pref != null && (c.getAvailableFrom() == null || !pref.isBefore(c.getAvailableFrom()));
            record(r, "Move-in date", pass, bool(c.getMoveInDateMandatory()));
        }

        if (bool(c.getLeaseDurationEnabled())) {
            Integer months = t.getRentalHistoryYears() != null ? t.getRentalHistoryYears() * 12 : null;
            boolean pass = c.getMinLeaseMonths() == null || (months != null && months >= c.getMinLeaseMonths());
            record(r, "Lease duration", pass, bool(c.getLeaseDurationMandatory()));
        }

        if (bool(c.getRentalReferencesEnabled())) {
            int refs = t.getRentalHistoryYears() != null ? t.getRentalHistoryYears() : 0;
            boolean pass = refs >= (c.getMinRentalReferences() == null ? 0 : c.getMinRentalReferences());
            record(r, "Rental references", pass, bool(c.getRentalReferencesMandatory()));
        }

        if (bool(c.getGuarantorEnabled())) {
            boolean pass = Boolean.TRUE.equals(t.getHasGuarantor());
            record(r, "Guarantor", pass, bool(c.getGuarantorMandatory()));
        }

        if (bool(c.getPetsEnabled())) {
            boolean pass = !Boolean.TRUE.equals(t.getHasPets()) || Boolean.TRUE.equals(c.getPetsAllowed());
            record(r, "Pets", pass, bool(c.getPetsMandatory()));
        }

        if (bool(c.getSmokingEnabled())) {
            boolean pass = !Boolean.TRUE.equals(t.getSmokes()) || Boolean.TRUE.equals(c.getSmokingAllowed());
            record(r, "Smoking", pass, bool(c.getSmokingMandatory()));
        }

        if (bool(c.getOtherEnabled())) {
            // Free-text requirement: cannot be auto-evaluated; route to manual review.
            record(r, "Other requirements", true, bool(c.getOtherMandatory()));
        }

        // Eligible iff no enabled mandatory criterion failed.
        boolean eligible = r.getMandatoryFailed().isEmpty();
        r.setEligible(eligible);

        int score = 100 - r.getMandatoryFailed().size() * 25 - r.getOptionalFailed().size() * 5;
        r.setScore(Math.max(0, Math.min(100, score)));
        r.setNotes(buildNotes(r));
        return r;
    }

    private void record(MatchEvaluationResult r, String name, boolean pass, boolean mandatory) {
        if (pass) {
            (mandatory ? r.getMandatoryPassed() : r.getOptionalPassed()).add(name);
        } else {
            (mandatory ? r.getMandatoryFailed() : r.getOptionalFailed()).add(name);
        }
    }

    private String buildNotes(MatchEvaluationResult r) {
        if (r.getMandatoryFailed().isEmpty())
            return "All mandatory requirements satisfied.";
        return "Did not satisfy mandatory: " + String.join(", ", r.getMandatoryFailed());
    }

    private boolean matchesList(String actual, String csv) {
        if (!hasText(csv))
            return true; // no restriction
        if (actual == null)
            return false;
        for (String s : csv.split(",")) {
            if (s.trim().equalsIgnoreCase(actual))
                return true;
        }
        return false;
    }

    // ============================================================
    // MATCH DASHBOARDS
    // ============================================================

    @Transactional(readOnly = true)
    public List<RenterMatchDto> getRenterMatches(Long tenantId) {
        List<RenterMatchDto> out = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        for (PropertyMatch m : propertyMatchRepository.findByTenantIdOrderByMatchedAtDesc(tenantId)) {
            Property p = m.getProperty();
            out.add(RenterMatchDto.builder()
                    .matchId(m.getId())
                    .status(m.getStatus() != null ? m.getStatus().name() : null)
                    .matchedAt(m.getMatchedAt())
                    .propertyId(p.getId())
                    .title(p.getTitle())
                    .city(p.getCity())
                    .state(p.getState())
                    .rentAmount(p.getRentAmount())
                    .images(parseStringList(p.getImages()))
                    .primaryImageUrl(primaryImage(p.getImages()))
                    .landlordId(p.getLandlord() != null ? p.getLandlord().getId() : null)
                    .landlordName(name(p.getLandlord(), names))
                    .build());
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<MatchedTenantDto> getMatchedTenants(Long landlordId) {
        List<MatchedTenantDto> out = new ArrayList<>();
        for (PropertyMatch m : propertyMatchRepository.findByLandlordIdOrderByMatchedAtDesc(landlordId)) {
            User tenantUser = m.getTenant();
            TenantProfile tp = tenantProfileRepository.findByUserId(tenantUser.getId()).orElse(null);
            Property p = m.getProperty();
            MatchedTenantDto.MatchedTenantDtoBuilder b = MatchedTenantDto.builder()
                    .matchId(m.getId())
                    .status(m.getStatus() != null ? m.getStatus().name() : null)
                    .matchedAt(m.getMatchedAt())
                    .tenantUserId(tenantUser.getId())
                    .propertyId(p.getId())
                    .propertyTitle(p.getTitle());
            if (tp != null) {
                b.firstName(tp.getFirstName())
                        .lastName(tp.getLastName())
                        .profileImageUrl(tp.getProfileImageUrl())
                        .age(tp.getAge())
                        .occupation(tp.getJobTitle())
                        .employmentStatus(tp.getEmploymentType() != null ? tp.getEmploymentType().name() : null)
                        .employmentVerified(tp.getIncomeVerified())
                        .monthlyIncome(tp.getMonthlyIncome())
                        .numOccupants(tp.getNumOccupants())
                        .preferredMoveInDate(tp.getPreferredMoveInDate() != null ? tp.getPreferredMoveInDate() : tp.getMoveInDate());
            } else {
                b.firstName(displayName(tenantUser));
            }
            b.qualifications(qualificationsFrom(m.getEvaluationJson()));
            out.add(b.build());
        }
        return out;
    }

    @Transactional
    public PropertyMatch accept(Long matchId, Long userId) {
        PropertyMatch m = loadMatch(matchId);
        ensureParticipant(m, userId);
        m.setStatus(PropertyMatchStatus.MATCHED);
        m.setRespondedAt(LocalDateTime.now());
        PropertyMatch saved = propertyMatchRepository.save(m);
        notify(other(m, userId), matchId, m.getProperty().getId(), "MATCH_ACCEPTED",
                "Your match is confirmed. You can now message each other.");
        return saved;
    }

    @Transactional
    public PropertyMatch decline(Long matchId, Long userId) {
        PropertyMatch m = loadMatch(matchId);
        ensureParticipant(m, userId);
        m.setStatus(PropertyMatchStatus.REJECTED);
        m.setDeclinedAt(LocalDateTime.now());
        PropertyMatch saved = propertyMatchRepository.save(m);
        notify(other(m, userId), matchId, m.getProperty().getId(), "MATCH_DECLINED",
                "A match was declined.");
        return saved;
    }

    @Transactional(readOnly = true)
    public PropertyMatch getMatchForUser(Long matchId, Long userId) {
        PropertyMatch m = loadMatch(matchId);
        ensureParticipant(m, userId);
        return m;
    }

    /** Liked properties for the renter's "Liked Properties" tab. */
    @Transactional(readOnly = true)
    public List<DiscoverPropertyDto> getRenterLikes(Long tenantId) {
        List<DiscoverPropertyDto> out = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        for (PropertyLike like : propertyLikeRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)) {
            Property p = like.getProperty();
            String matchStatus = propertyMatchRepository.findByPropertyIdAndTenantId(p.getId(), tenantId)
                    .map(m -> m.getStatus() != null ? m.getStatus().name() : null)
                    .orElse(null);
            out.add(toDiscoverDto(p,
                    like.getStatus() != null ? like.getStatus().name() : null,
                    matchStatus,
                    names));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<PropertyMatchNotification> getNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public long markNotificationsRead(Long userId) {
        List<PropertyMatchNotification> unread = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
        return unread.size();
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private Property loadProperty(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));
    }

    private User loadUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private PropertyMatch loadMatch(Long id) {
        return propertyMatchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + id));
    }

    private void ensureParticipant(PropertyMatch m, Long userId) {
        boolean participant = userId.equals(m.getTenant().getId())
                || (m.getLandlord() != null && userId.equals(m.getLandlord().getId()));
        if (!participant)
            throw new IllegalArgumentException("You are not a participant of this match");
    }

    private Long other(PropertyMatch m, Long userId) {
        if (userId.equals(m.getTenant().getId()))
            return m.getLandlord() != null ? m.getLandlord().getId() : null;
        return m.getTenant().getId();
    }

    private void notify(Long userId, Long matchId, Long propertyId, String type, String message) {
        if (userId == null)
            return;
        try {
            notificationRepository.save(PropertyMatchNotification.builder()
                    .userId(userId).matchId(matchId).propertyId(propertyId)
                    .type(type).message(message).build());
        } catch (Exception e) {
            log.warn("Failed to persist match notification for user {}: {}", userId, e.getMessage());
        }
    }

    private void safeWebSocket(Long userId, Long matchId) {
        try {
            webSocketNotificationService.notifyNewMatch(userId, matchId);
        } catch (Exception e) {
            log.debug("WebSocket notification skipped: {}", e.getMessage());
        }
    }

    private void safeWhatsApp(Long userId, String message) {
        if (userId == null || whatsAppService == null)
            return;
        try {
            whatsAppService.sendMessageAsync(userId, message,
                    com.househunt.model.enums.NotificationType.MATCH);
        } catch (Exception e) {
            log.debug("WhatsApp notification skipped: {}", e.getMessage());
        }
    }

    private DiscoverPropertyDto toDiscoverDto(Property p, String likeStatus, String matchStatus, Map<Long, String> names) {
        List<String> images = parseStringList(p.getImages());
        return DiscoverPropertyDto.builder()
                .propertyId(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .propertyType(p.getPropertyType() != null ? p.getPropertyType().name() : null)
                .addressLine1(p.getAddressLine1())
                .neighbourhood(p.getNeighbourhood())
                .city(p.getCity())
                .state(p.getState())
                .rentAmount(p.getRentAmount())
                .bedrooms(p.getBedrooms())
                .bathrooms(p.getBathrooms())
                .hasFurnished(p.getHasFurnished())
                .hasParking(p.getHasParking())
                .petFriendly(p.getPetFriendly())
                .amenities(parseStringList(p.getAmenities()))
                .images(images)
                .primaryImageUrl(primaryImage(p.getImages()))
                .photoCount(images.size())
                .availableFrom(p.getAvailableFrom())
                .landlordId(p.getLandlord() != null ? p.getLandlord().getId() : null)
                .landlordName(name(p.getLandlord(), names))
                .likeStatus(likeStatus)
                .matchStatus(matchStatus)
                .build();
    }

    private MatchingCriteriaDto toCriteriaDto(PropertyMatchingCriteria e) {
        return MatchingCriteriaDto.builder()
                .id(e.getId())
                .propertyId(e.getProperty().getId())
                .ageEnabled(e.getAgeEnabled()).ageMandatory(e.getAgeMandatory()).ageMin(e.getAgeMin()).ageMax(e.getAgeMax())
                .occupationEnabled(e.getOccupationEnabled()).occupationMandatory(e.getOccupationMandatory()).occupationValue(e.getOccupationValue())
                .incomeEnabled(e.getIncomeEnabled()).incomeMandatory(e.getIncomeMandatory()).minMonthlyIncome(e.getMinMonthlyIncome())
                .employmentVerificationEnabled(e.getEmploymentVerificationEnabled()).employmentVerificationMandatory(e.getEmploymentVerificationMandatory())
                .occupantsEnabled(e.getOccupantsEnabled()).occupantsMandatory(e.getOccupantsMandatory()).maxOccupants(e.getMaxOccupants())
                .moveInDateEnabled(e.getMoveInDateEnabled()).moveInDateMandatory(e.getMoveInDateMandatory()).availableFrom(e.getAvailableFrom())
                .leaseDurationEnabled(e.getLeaseDurationEnabled()).leaseDurationMandatory(e.getLeaseDurationMandatory()).minLeaseMonths(e.getMinLeaseMonths())
                .rentalReferencesEnabled(e.getRentalReferencesEnabled()).rentalReferencesMandatory(e.getRentalReferencesMandatory()).minRentalReferences(e.getMinRentalReferences())
                .guarantorEnabled(e.getGuarantorEnabled()).guarantorMandatory(e.getGuarantorMandatory())
                .petsEnabled(e.getPetsEnabled()).petsMandatory(e.getPetsMandatory()).petsAllowed(e.getPetsAllowed())
                .smokingEnabled(e.getSmokingEnabled()).smokingMandatory(e.getSmokingMandatory()).smokingAllowed(e.getSmokingAllowed())
                .otherEnabled(e.getOtherEnabled()).otherMandatory(e.getOtherMandatory()).otherValue(e.getOtherValue())
                .genderEnabled(e.getGenderEnabled()).genderValue(e.getGenderValue())
                .ethnicityEnabled(e.getEthnicityEnabled()).ethnicityValue(e.getEthnicityValue())
                .religionEnabled(e.getReligionEnabled()).religionValue(e.getReligionValue())
                .maritalStatusEnabled(e.getMaritalStatusEnabled()).maritalStatusValue(e.getMaritalStatusValue())
                .build();
    }

    private List<String> qualificationsFrom(String evaluationJson) {
        if (!hasText(evaluationJson))
            return Collections.emptyList();
        try {
            MatchEvaluationResult r = objectMapper.readValue(evaluationJson, MatchEvaluationResult.class);
            return r.getMandatoryPassed();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> parseStringList(String json) {
        if (!hasText(json))
            return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String primaryImage(String imagesJson) {
        List<String> images = parseStringList(imagesJson);
        return images.isEmpty() ? null : images.get(0);
    }

    private String safeTitle(Property p) {
        return p.getTitle() != null ? p.getTitle() : "a property";
    }

    /** Best-effort human name for a user, resolved from their profile. */
    private String displayName(User u) {
        if (u == null)
            return null;
        Long id = u.getId();
        if (id != null) {
            TenantProfile tp = tenantProfileRepository.findByUserId(id).orElse(null);
            if (tp != null && hasText(tp.getFirstName())) {
                return hasText(tp.getLastName()) ? tp.getFirstName() + " " + tp.getLastName() : tp.getFirstName();
            }
            LandlordProfile lp = landlordProfileRepository.findByUserId(id).orElse(null);
            if (lp != null && hasText(lp.getFirstName())) {
                return hasText(lp.getLastName()) ? lp.getFirstName() + " " + lp.getLastName() : lp.getFirstName();
            }
        }
        if (u.getEmail() != null && u.getEmail().contains("@"))
            return u.getEmail().substring(0, u.getEmail().indexOf('@'));
        return u.getEmail();
    }

    /** Cached variant of {@link #displayName(User)} for request-scoped reuse. */
    private String name(User u, Map<Long, String> cache) {
        if (u == null)
            return null;
        Long id = u.getId();
        if (cache != null && cache.containsKey(id))
            return cache.get(id);
        String resolved = displayName(u);
        if (cache != null)
            cache.put(id, resolved);
        return resolved;
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private boolean bool(Boolean b) {
        return Boolean.TRUE.equals(b);
    }

    private int normalizePage(Integer page) {
        if (page == null || page < 1)
            return 1;
        return page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1)
            return DEFAULT_PAGE_SIZE;
        return Math.min(size, MAX_PAGE_SIZE);
    }
}