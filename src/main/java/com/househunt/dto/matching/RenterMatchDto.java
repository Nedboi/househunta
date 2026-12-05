package com.househunt.dto.matching;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A match card in the renter's "My Matches" dashboard.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RenterMatchDto {

    private Long matchId;
    private String status;
    private LocalDateTime matchedAt;

    private Long propertyId;
    private String title;
    private String city;
    private String state;
    private BigDecimal rentAmount;
    private List<String> images;
    private String primaryImageUrl;

    private Long landlordId;
    private String landlordName;
    private String landlordPhone;
    private Boolean landlordVerified;
}