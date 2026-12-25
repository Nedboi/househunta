package com.househunt.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.househunt.model.enums.ListingStatus;
import com.househunt.model.enums.PropertyType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLRestriction("is_deleted = false")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "landlord_id", nullable = false)
    @JsonIgnore
    private User landlord;

    @Column(nullable = false)
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false)
    @NotNull(message = "Property type is required")
    private PropertyType propertyType;

    @Column(name = "address_line1", nullable = false)
    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 must not exceed 255 characters")
    private String addressLine1;

    @Column(name = "address_line2")
    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    private String addressLine2;

    @Column(name = "neighbourhood", length = 150)
    @Size(max = 150, message = "Neighbourhood must not exceed 150 characters")
    private String neighbourhood;

    @Column(nullable = false)
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Column(nullable = false)
    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Column(name = "zip_code", nullable = false)
    @NotBlank(message = "Zip code is required")
    @Size(max = 20, message = "Zip code must not exceed 20 characters")
    private String zipCode;

    @Column
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    private BigDecimal latitude;

    @Column
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    private BigDecimal longitude;

    @Column(nullable = false)
    @Builder.Default
    @Min(value = 0, message = "Bedrooms cannot be negative")
    @Max(value = 50, message = "Bedrooms cannot exceed 50")
    private Integer bedrooms = 0;

    @Column(nullable = false)
    @Builder.Default
    @DecimalMin(value = "0.0", message = "Bathrooms cannot be negative")
    @DecimalMax(value = "20.0", message = "Bathrooms cannot exceed 20")
    private BigDecimal bathrooms = BigDecimal.ONE;

    @Column(name = "square_feet")
    @Min(value = 0, message = "Square feet cannot be negative")
    @Max(value = 100000, message = "Square feet cannot exceed 100000")
    private Integer squareFeet;

    @Column(name = "rent_amount", nullable = false)
    @NotNull(message = "Rent amount is required")
    @DecimalMin(value = "0.01", message = "Rent amount must be greater than 0")
    @DecimalMax(value = "99999999.99", message = "Rent amount must not exceed 99,999,999.99")
    private BigDecimal rentAmount;

    @Column(name = "deposit_amount", nullable = false)
    @Builder.Default
    @DecimalMin(value = "0.0", message = "Deposit amount cannot be negative")
    @DecimalMax(value = "99999999.99", message = "Deposit amount must not exceed 99,999,999.99")
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(columnDefinition = "JSON")
    private String amenities;

    @Column(name = "has_parking")
    @Builder.Default
    private Boolean hasParking = false;

    @Column(name = "has_ac")
    @Builder.Default
    private Boolean hasAc = false;

    @Column(name = "has_furnished")
    @Builder.Default
    private Boolean hasFurnished = false;

    @Column(name = "pet_friendly")
    @Builder.Default
    private Boolean petFriendly = false;

    @Column(columnDefinition = "JSON")
    private String images;

    @Column(name = "virtual_tour_url")
    @Size(max = 500, message = "Virtual tour URL must not exceed 500 characters")
    private String virtualTourUrl;

    @Column(name = "videos")
    private String videos;

    @Column(name = "is_available")
    @Builder.Default
    private Boolean isAvailable = true;

    @Column(name = "max_matches")
    @Builder.Default
    @Min(value = 1, message = "Max matches must be at least 1")
    @Max(value = 100, message = "Max matches cannot exceed 100")
    private Integer maxMatches = 10;

    @Column(name = "current_matches")
    @Builder.Default
    @Min(value = 0, message = "Current matches cannot be negative")
    private Integer currentMatches = 0;

    @Column(name = "available_from")
    @Future(message = "Available from date must be in the future")
    private LocalDate availableFrom;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_status", nullable = false)
    @Builder.Default
    private ListingStatus listingStatus = ListingStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Soft delete fields
    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    // Application deadline
    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;
}
