package com.househunt.dto.location;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationResponse {

    private Long id;
    private String name;
    private String city;
    private String state;
    private String country;
    private Long parentId;
    private String parentName;
    private Double latitude;
    private Double longitude;
    private Boolean isActive;
    private String fullName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // For hierarchical representation
    private List<LocationResponse> children;
}