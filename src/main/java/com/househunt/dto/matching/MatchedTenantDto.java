package com.househunt.dto.matching;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A matched-renter card in the owner's "Matched Tenants" dashboard.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchedTenantDto {

    private Long matchId;
    private String status;
    private LocalDateTime matchedAt;

    private Long tenantUserId;
    private String firstName;
    private String lastName;
    private String profileImageUrl;
    private Integer age;

    private String occupation;
    private String employmentStatus;
    private Boolean employmentVerified;
    private BigDecimal monthlyIncome;
    private Integer numOccupants;
    private LocalDate preferredMoveInDate;

    /** Objective qualifications the renter satisfied (e.g. "Income", "Guarantor"). */
    private List<String> qualifications;

    private Long propertyId;
    private String propertyTitle;
}