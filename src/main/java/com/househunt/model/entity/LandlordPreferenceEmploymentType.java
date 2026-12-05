package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "landlord_preference_employment_type", uniqueConstraints = @UniqueConstraint(columnNames = {
        "preference_id", "employment_type" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandlordPreferenceEmploymentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preference_id", nullable = false)
    private LandlordPreference preference;

    @Column(name = "employment_type", nullable = false, length = 50)
    private String employmentType;
}