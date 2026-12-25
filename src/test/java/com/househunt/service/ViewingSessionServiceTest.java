package com.househunt.service;

import com.househunt.dto.viewing.AttendanceUpdateRequest;
import com.househunt.dto.viewing.AttendanceUpdateRequest.AttendanceChange;
import com.househunt.dto.viewing.CreateViewingSessionRequest;
import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.ResourceConflictException;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.model.entity.User;
import com.househunt.model.entity.ViewingRegistration;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ListingStatus;
import com.househunt.model.enums.ViewingAttendanceStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.RetainerPaymentRepository;
import com.househunt.repository.UserRepository;
import com.househunt.repository.ViewingRegistrationRepository;
import com.househunt.repository.ViewingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ViewingSessionServiceTest {

    @Mock
    private ViewingSessionRepository viewingSessionRepository;
    @Mock
    private ViewingRegistrationRepository viewingRegistrationRepository;
    @Mock
    private PropertyRepository propertyRepository;
    @Mock
    private AgentRepository agentRepository;
    @Mock
    private PropertyAgentRepository propertyAgentRepository;
    @Mock
    private SubscriptionService subscriptionService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ViewingNotificationService viewingNotificationService;
    @Mock
    private RetainerPaymentRepository retainerPaymentRepository;

    private ViewingSessionService service;

    private Property property;
    private Agent agent;
    private PropertyAgent propertyAgent;

    @BeforeEach
    void setUp() {
        service = new ViewingSessionService(viewingSessionRepository, viewingRegistrationRepository,
                propertyRepository, agentRepository, propertyAgentRepository, subscriptionService,
                userRepository, viewingNotificationService);

        property = Property.builder()
                .id(1L)
                .title("2-Bedroom Apartment")
                .addressLine1("Lekki Phase 1")
                .isAvailable(true)
                .listingStatus(ListingStatus.ACTIVE)
                .build();
        agent = Agent.builder().id(10L).isActive(true).build();
        propertyAgent = PropertyAgent.builder()
                .property(property)
                .agent(agent)
                .isActive(true)
                .build();
    }

    private CreateViewingSessionRequest createRequest() {
        return CreateViewingSessionRequest.builder()
                .propertyId(1L)
                .agentId(10L)
                .scheduledDate(LocalDate.now().plusDays(7))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .capacity(null)
                .meetingLocation("Lekki Phase 1")
                .instructions(null)
                .build();
    }

    @Test
    void createSession_success_setsOpenStatus() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(propertyAgentRepository.findByPropertyIdAndIsActiveTrue(1L)).thenReturn(Optional.of(propertyAgent));
        when(agentRepository.findById(10L)).thenReturn(Optional.of(agent));
        when(viewingSessionRepository.save(any(ViewingSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var dto = service.create(createRequest());

        assertNotNull(dto);
        assertEquals(ViewingSessionStatus.OPEN, dto.getStatus());
        assertNull(dto.getCapacity());
    }

    @Test
    void createSession_agentWithoutPropertyAssignment_throws() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(propertyAgentRepository.findByPropertyIdAndIsActiveTrue(1L)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> service.create(createRequest()));
    }

    @Test
    void join_withoutActiveSubscription_throwsAccessDenied() {
        User renter = User.builder().id(100L).email("r@example.com").build();
        when(userRepository.findById(100L)).thenReturn(Optional.of(renter));
        when(subscriptionService.hasActiveSubscription(100L)).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.join(1L, 100L));
    }

    @Test
    void join_duplicateRegistration_throwsConflict() {
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingSession session = sampleSession();
        when(userRepository.findById(100L)).thenReturn(Optional.of(renter));
        when(subscriptionService.hasActiveSubscription(100L)).thenReturn(true);
        when(viewingSessionRepository.findWithLockById(1L)).thenReturn(Optional.of(session));
        when(viewingRegistrationRepository.existsByViewingSessionIdAndRenterId(1L, 100L)).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> service.join(1L, 100L));
    }

    @Test
    void join_capacityFull_throwsIllegalState() {
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingSession session = sampleSession();
        session.setCapacity(1);
        when(userRepository.findById(100L)).thenReturn(Optional.of(renter));
        when(subscriptionService.hasActiveSubscription(100L)).thenReturn(true);
        when(viewingSessionRepository.findWithLockById(1L)).thenReturn(Optional.of(session));
        when(viewingRegistrationRepository.countByViewingSessionIdAndRegistrationStatus(1L,
                ViewingRegistrationStatus.CONFIRMED)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> service.join(1L, 100L));
    }

    @Test
    void join_success_createsConfirmedRegistration() {
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingSession session = sampleSession();
        when(userRepository.findById(100L)).thenReturn(Optional.of(renter));
        when(subscriptionService.hasActiveSubscription(100L)).thenReturn(true);
        when(viewingSessionRepository.findWithLockById(1L)).thenReturn(Optional.of(session));
        when(viewingRegistrationRepository.existsByViewingSessionIdAndRenterId(1L, 100L)).thenReturn(false);
        when(viewingRegistrationRepository.countByViewingSessionIdAndRegistrationStatus(1L,
                ViewingRegistrationStatus.CONFIRMED)).thenReturn(0L);
        when(viewingRegistrationRepository.save(any(ViewingRegistration.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var result = service.join(1L, 100L);

        assertNotNull(result);
        verify(viewingRegistrationRepository).save(any(ViewingRegistration.class));
    }

    @Test
    void leave_cancelsRegistration_andKeepsRecord() {
        ViewingSession session = sampleSession();
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingRegistration registration = ViewingRegistration.builder()
                .viewingSession(session)
                .renter(renter)
                .registrationStatus(ViewingRegistrationStatus.CONFIRMED)
                .attendanceStatus(ViewingAttendanceStatus.PENDING)
                .registeredAt(LocalDateTime.now())
                .build();
        when(viewingRegistrationRepository.findByViewingSessionIdAndRenterId(1L, 100L))
                .thenReturn(Optional.of(registration));
        when(viewingRegistrationRepository.countByViewingSessionIdAndRegistrationStatus(1L,
                ViewingRegistrationStatus.CONFIRMED)).thenReturn(0L);

        service.leave(1L, 100L);

        assertTrue(registration.isCancelled());
        assertEquals(ViewingRegistrationStatus.CANCELLED, registration.getRegistrationStatus());
    }

    @Test
    void setAttendance_marksParticipantAttendance() {
        ViewingSession session = sampleSession();
        when(viewingSessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(agentRepository.findByUserId(10L)).thenReturn(Optional.of(agent));
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingRegistration registration = ViewingRegistration.builder()
                .viewingSession(session)
                .renter(renter)
                .registrationStatus(ViewingRegistrationStatus.CONFIRMED)
                .attendanceStatus(ViewingAttendanceStatus.PENDING)
                .registeredAt(LocalDateTime.now())
                .build();
        when(viewingRegistrationRepository.findByViewingSessionIdAndRenterId(1L, 100L))
                .thenReturn(Optional.of(registration));

        AttendanceUpdateRequest request = new AttendanceUpdateRequest();
        request.setChanges(List.of(new AttendanceChange(100L, ViewingAttendanceStatus.ATTENDED)));
        service.setAttendance(1L, 10L, request);

        assertEquals(ViewingAttendanceStatus.ATTENDED, registration.getAttendanceStatus());
    }

    @Test
    void confirmRenterAttendance_afterSessionEnd_marksAttendance() {
        ViewingSession session = sampleSession();
        session.setScheduledDate(LocalDate.now().minusDays(1));
        User renter = User.builder().id(100L).email("r@example.com").build();
        ViewingRegistration registration = ViewingRegistration.builder()
                .viewingSession(session)
                .renter(renter)
                .registrationStatus(ViewingRegistrationStatus.CONFIRMED)
                .attendanceStatus(ViewingAttendanceStatus.PENDING)
                .registeredAt(LocalDateTime.now())
                .build();

        when(viewingRegistrationRepository.findByViewingSessionIdAndRenterId(1L, 100L))
                .thenReturn(Optional.of(registration));

        var result = service.confirmRenterAttendance(1L, 100L, ViewingAttendanceStatus.ATTENDED);

        assertNotNull(result);
        assertEquals(ViewingAttendanceStatus.ATTENDED, registration.getAttendanceStatus());
    }

    @Test
    void agentRetainerService_fiveCompletedSessions_triggersPaymentOnce() {
        com.househunt.service.AgentRetainerService retainerService =
                new com.househunt.service.AgentRetainerService(retainerPaymentRepository,
                        viewingSessionRepository, agentRepository);

        List<ViewingSession> completed = List.of(
                sampleCompletedSession(agent.getId(), LocalDate.now()),
                sampleCompletedSession(agent.getId(), LocalDate.now()),
                sampleCompletedSession(agent.getId(), LocalDate.now()),
                sampleCompletedSession(agent.getId(), LocalDate.now()),
                sampleCompletedSession(agent.getId(), LocalDate.now())
        );
        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)).thenReturn(completed);
        List<com.househunt.model.entity.RetainerPayment> savedPayments = new java.util.ArrayList<>();
        when(retainerPaymentRepository.findByAgentIdAndMonth(eq(10L), anyString()))
                .thenAnswer(inv -> savedPayments.isEmpty() ? Optional.<com.househunt.model.entity.RetainerPayment>empty()
                        : Optional.of(savedPayments.get(0)));
        when(agentRepository.findById(10L)).thenReturn(Optional.of(agent));
        when(retainerPaymentRepository.save(any())).thenAnswer(inv -> {
            com.househunt.model.entity.RetainerPayment p = inv.getArgument(0);
            savedPayments.add(p);
            return p;
        });

        retainerService.evaluateAgentMonthlyRetainer(10L);
        retainerService.evaluateAgentMonthlyRetainer(10L);

        verify(retainerPaymentRepository, times(1)).save(any());
    }

    private ViewingSession sampleSession() {
        return ViewingSession.builder()
                .property(property)
                .agent(agent)
                .scheduledDate(LocalDate.now().plusDays(7))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .status(ViewingSessionStatus.OPEN)
                .build();
    }

    private ViewingSession sampleCompletedSession(Long agentId, LocalDate date) {
        return ViewingSession.builder()
                .property(property)
                .agent(Agent.builder().id(agentId).build())
                .scheduledDate(date)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .status(ViewingSessionStatus.COMPLETED)
                .build();
    }
}
