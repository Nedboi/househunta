package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "landlord_preference_education_level", uniqueConstraints = @UniqueConstraint(columnNames = {
        "preference_id", "education_level" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandlordPreferenceEducationLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preference_id", nullable = false)
    private LandlordPreference preference;

    @Column(name = "education_level", nullable = false, length = 50)
    private String educationLevel;
}