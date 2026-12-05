package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "landlord_preference_marital_status", uniqueConstraints = @UniqueConstraint(columnNames = {
        "preference_id", "status" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandlordPreferenceMaritalStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preference_id", nullable = false)
    private LandlordPreference preference;

    @Column(name = "status", nullable = false, length = 50)
    private String status;
}