package com.househunt.dto.location;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantPreferredLocationsRequest {

    @NotEmpty(message = "At least one location must be selected")
    private List<Long> locationIds;
}