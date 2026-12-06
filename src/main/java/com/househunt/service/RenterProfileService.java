package com.househunt.service;

import com.househunt.dto.matching.RenterProfileDto;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.entity.User;
import com.househunt.model.enums.EmploymentType;
import com.househunt.model.enums.Gender;
import com.househunt.model.enums.IncomeRange;
import com.househunt.model.enums.MaritalStatus;
import com.househunt.repository.TenantProfileRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read / update the renter's tenancy profile (objective + voluntary fields).
 */
@Service
@RequiredArgsConstructor
public class RenterProfileService {

    private final TenantProfileRepository tenantProfileRepository;
    private final UserRepository userRepository;
    private final WhatsAppNotificationService whatsAppNotificationService;

    @Transactional(readOnly = true)
    public RenterProfileDto get(Long userId) {
        return toDto(tenantProfileRepository.findByUserId(userId).orElse(null));
    }

    @Transactional
    public RenterProfileDto update(Long userId, RenterProfileDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        TenantProfile p = tenantProfileRepository.findByUserId(userId).orElseGet(() -> TenantProfile.builder()
                .user(user)
                .firstName(dto.getFirstName() != null ? dto.getFirstName() : "New")
                .lastName(dto.getLastName() != null ? dto.getLastName() : "Renter")
                .gender(dto.getGender() != null ? dto.getGender() : Gender.OTHER)
                .maritalStatus(dto.getMaritalStatus() != null ? dto.getMaritalStatus() : MaritalStatus.SINGLE)
                .employmentType(dto.getEmploymentType() != null ? dto.getEmploymentType() : EmploymentType.EMPLOYED)
                .incomeRange(IncomeRange.X30K_50K)
                .educationLevel(com.househunt.model.enums.EducationLevel.BACHELORS)
                .build());

        if (dto.getFirstName() != null) p.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) p.setLastName(dto.getLastName());
        if (dto.getPhone() != null) p.setPhone(dto.getPhone());
        if (dto.getDateOfBirth() != null) p.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null) p.setGender(dto.getGender());
        if (dto.getMaritalStatus() != null) p.setMaritalStatus(dto.getMaritalStatus());
        if (dto.getEmploymentType() != null) p.setEmploymentType(dto.getEmploymentType());
        if (dto.getEmploymentStatus() != null) p.setEmploymentStatus(dto.getEmploymentStatus());
        if (dto.getJobTitle() != null) p.setJobTitle(dto.getJobTitle());
        if (dto.getEmployerName() != null) p.setEmployerName(dto.getEmployerName());
        if (dto.getIncomeVerified() != null) p.setIncomeVerified(dto.getIncomeVerified());
        if (dto.getMonthlyIncome() != null) p.setMonthlyIncome(dto.getMonthlyIncome());
        if (dto.getNumOccupants() != null) p.setNumOccupants(dto.getNumOccupants());
        if (dto.getPreferredMoveInDate() != null) p.setPreferredMoveInDate(dto.getPreferredMoveInDate());
        if (dto.getMoveInDate() != null) p.setMoveInDate(dto.getMoveInDate());
        if (dto.getHasGuarantor() != null) p.setHasGuarantor(dto.getHasGuarantor());
        if (dto.getHasPets() != null) p.setHasPets(dto.getHasPets());
        if (dto.getSmokes() != null) p.setSmokes(dto.getSmokes());
        if (dto.getEthnicity() != null) p.setEthnicity(dto.getEthnicity());
        if (dto.getReligion() != null) p.setReligion(dto.getReligion());
        if (dto.getMinBudget() != null) p.setMinBudget(dto.getMinBudget());
        if (dto.getMaxBudget() != null) p.setMaxBudget(dto.getMaxBudget());

        TenantProfile saved = tenantProfileRepository.save(p);
        try {
            whatsAppNotificationService.profileCompleted(userId);
        } catch (Exception e) {
            // best-effort
        }
        return toDto(saved);
    }

    private RenterProfileDto toDto(TenantProfile p) {
        if (p == null)
            return RenterProfileDto.builder().build();
        return RenterProfileDto.builder()
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .phone(p.getPhone())
                .dateOfBirth(p.getDateOfBirth())
                .age(p.getAge())
                .gender(p.getGender())
                .maritalStatus(p.getMaritalStatus())
                .employmentType(p.getEmploymentType())
                .employmentStatus(p.getEmploymentStatus())
                .jobTitle(p.getJobTitle())
                .employerName(p.getEmployerName())
                .incomeVerified(p.getIncomeVerified())
                .monthlyIncome(p.getMonthlyIncome())
                .numOccupants(p.getNumOccupants())
                .preferredMoveInDate(p.getPreferredMoveInDate())
                .moveInDate(p.getMoveInDate())
                .hasGuarantor(p.getHasGuarantor())
                .hasPets(p.getHasPets())
                .smokes(p.getSmokes())
                .ethnicity(p.getEthnicity())
                .religion(p.getReligion())
                .minBudget(p.getMinBudget())
                .maxBudget(p.getMaxBudget())
                .build();
    }
}