package com.househunt.service;

import com.househunt.dto.matching.MatchEvaluationResult;
import com.househunt.model.entity.PropertyMatchingCriteria;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.enums.EmploymentType;
import com.househunt.model.enums.Gender;
import com.househunt.model.enums.MaritalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the swipe-to-match evaluation engine (scenarios A, B, C).
 * The engine is pure logic, so dependencies are not required.
 */
class PropertyMatchingServiceTest {

    private PropertyMatchingService service;
    private TenantProfile qualified;

    @BeforeEach
    void setUp() {
        // All collaborators are unused by evaluate(); nulls are acceptable.
        service = new PropertyMatchingService(null, null, null, null, null, null, null, null, null, null, null, null, null);

        qualified = TenantProfile.builder()
                .firstName("Ada")
                .lastName("Obi")
                .dateOfBirth(LocalDate.of(1990, 5, 20)) // age ~35
                .gender(Gender.FEMALE)
                .maritalStatus(MaritalStatus.SINGLE)
                .employmentType(EmploymentType.EMPLOYED)
                .incomeVerified(true)
                .monthlyIncome(new BigDecimal("500000"))
                .numOccupants(2)
                .hasGuarantor(true)
                .hasPets(false)
                .smokes(false)
                .build();
    }

    private PropertyMatchingCriteria baseCriteria() {
        return PropertyMatchingCriteria.builder()
                .ageEnabled(true).ageMandatory(true).ageMin(18).ageMax(99)
                .incomeEnabled(true).incomeMandatory(true).minMonthlyIncome(new BigDecimal("300000"))
                .employmentVerificationEnabled(true).employmentVerificationMandatory(true)
                .occupantsEnabled(true).occupantsMandatory(true).maxOccupants(4)
                .guarantorEnabled(true).guarantorMandatory(true)
                .petsEnabled(true).petsMandatory(false).petsAllowed(false)
                .smokingEnabled(true).smokingMandatory(false).smokingAllowed(false)
                .build();
    }

    @Test
    void scenarioA_qualifiedRenterCreatesEligibility() {
        MatchEvaluationResult r = service.evaluate(qualified, baseCriteria());
        assertTrue(r.isEligible(), "All mandatory criteria satisfied");
        assertTrue(r.getMandatoryFailed().isEmpty());
        assertFalse(r.getMandatoryPassed().isEmpty());
    }

    @Test
    void scenarioB_failedMandatoryIncomeBlocksMatch() {
        TenantProfile poor = TenantProfile.builder()
                .firstName("Bola").lastName("Ade")
                .dateOfBirth(LocalDate.of(1992, 1, 1))
                .gender(Gender.MALE).maritalStatus(MaritalStatus.SINGLE)
                .employmentType(EmploymentType.EMPLOYED)
                .incomeVerified(true)
                .monthlyIncome(new BigDecimal("100000"))
                .numOccupants(2).hasGuarantor(true)
                .build();

        MatchEvaluationResult r = service.evaluate(poor, baseCriteria());
        assertFalse(r.isEligible());
        assertTrue(r.getMandatoryFailed().contains("Monthly income"));
    }

    @Test
    void scenarioC_propertySpecificPreferencesAreIndependent() {
        TenantProfile noGuarantor = TenantProfile.builder()
                .firstName("Chidi").lastName("Eze")
                .dateOfBirth(LocalDate.of(1988, 3, 3))
                .gender(Gender.MALE).maritalStatus(MaritalStatus.SINGLE)
                .employmentType(EmploymentType.SELF_EMPLOYED)
                .incomeVerified(true)
                .monthlyIncome(new BigDecimal("900000"))
                .numOccupants(1).hasGuarantor(false)
                .build();

        // Property A requires a guarantor; Property B does not.
        PropertyMatchingCriteria a = baseCriteria();
        PropertyMatchingCriteria b = baseCriteria();
        b.setGuarantorEnabled(false);
        b.setGuarantorMandatory(false);
        b.setAgeEnabled(false);
        b.setAgeMandatory(false);
        b.setEmploymentVerificationEnabled(false);
        b.setEmploymentVerificationMandatory(false);

        assertFalse(service.evaluate(noGuarantor, a).isEligible(),
                "Property A: guarantor mandatory and missing");
        assertTrue(service.evaluate(noGuarantor, b).isEligible(),
                "Property B: guarantor not required");

        // The two criteria objects are independent (no shared mutation).
        assertTrue(a.getGuarantorMandatory());
        assertFalse(b.getGuarantorMandatory());
    }

    @Test
    void profileAttributesNeverAffectEligibility() {
        PropertyMatchingCriteria c = baseCriteria();
        c.setGenderEnabled(true); c.setGenderValue("FEMALE");
        c.setReligionEnabled(true); c.setReligionValue("Christianity");
        c.setEthnicityEnabled(true); c.setEthnicityValue("Igbo");

        // Renter differs on every profile attribute but meets objective criteria.
        TenantProfile different = TenantProfile.builder()
                .firstName("Zainab").lastName("Bello")
                .dateOfBirth(LocalDate.of(1995, 7, 7))
                .gender(Gender.FEMALE).maritalStatus(MaritalStatus.SINGLE)
                .employmentType(EmploymentType.EMPLOYED)
                .incomeVerified(true)
                .monthlyIncome(new BigDecimal("700000"))
                .numOccupants(3).hasGuarantor(true)
                .ethnicity("Hausa").religion("Islam")
                .build();

        assertTrue(service.evaluate(different, c).isEligible(),
                "Profile attributes must not drive eligibility");
    }
}