package com.househunt.service;

import com.househunt.config.TestRedisConfig;
import com.househunt.model.entity.*;
import com.househunt.model.enums.AppointmentStatus;
import com.househunt.model.enums.MatchStatus;
import com.househunt.model.enums.PropertyType;
import com.househunt.model.enums.UserRole;
import com.househunt.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Integration test for Phase 6: System Integration
 * Verifies match → agent routing, chat system, and appointment linking
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestRedisConfig.class)
@Transactional
public class MatchAgentIntegrationTest {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PropertyRepository propertyRepository;

        @Autowired
        private AgentRepository agentRepository;

        @Autowired
        private PropertyAgentRepository propertyAgentRepository;

        @Autowired
        private ConversationRepository conversationRepository;

        @Autowired
        private MatchService matchService;

        @Autowired
        private AppointmentService appointmentService;

        @MockitoBean(name = "redisTemplate")
        private RedisTemplate<String, Object> redisTemplate;

        @MockitoBean
        private ValueOperations<String, Object> valueOperations;

        private User landlord;
        private User tenant;
        private User agentUser;
        private Property property;
        private Agent agent;

        @BeforeEach
        void setUp() {
                when(redisTemplate.opsForValue()).thenReturn(valueOperations);
                when(valueOperations.increment(anyString())).thenReturn(1L);

                // Create landlord
                landlord = User.builder()
                                .email("landlord@test.com")
                                .passwordHash("hash")
                                .role(UserRole.LANDLORD)
                                .isActive(true)
                                .build();
                landlord = userRepository.save(landlord);

                // Create tenant
                tenant = User.builder()
                                .email("tenant@test.com")
                                .passwordHash("hash")
                                .role(UserRole.TENANT)
                                .isActive(true)
                                .build();
                tenant = userRepository.save(tenant);

                // Create agent user
                agentUser = User.builder()
                                .email("agent@test.com")
                                .passwordHash("hash")
                                .role(UserRole.AGENT)
                                .isActive(true)
                                .build();
                agentUser = userRepository.save(agentUser);

                // Create agent profile
                agent = Agent.builder()
                                .user(agentUser)
                                .firstName("Test")
                                .lastName("Agent")
                                .phone("1234567890")
                                .companyName("Test Realty")
                                .isActive(true)
                                .isVerified(true)
                                .build();
                agent = agentRepository.save(agent);

                // Create property
                property = Property.builder()
                                .landlord(landlord)
                                .title("Test Property")
                                .description("Test Description")
                                .propertyType(PropertyType.APARTMENT)
                                .rentAmount(new BigDecimal("1500.00"))
                                .bedrooms(2)
                                .bathrooms(new BigDecimal("1.0"))
                                .addressLine1("123 Test St")
                                .city("Test City")
                                .state("TS")
                                .zipCode("12345")
                                .isAvailable(true)
                                .build();
                property = propertyRepository.save(property);
        }

        @Test
        void testMatchRoutesToAgentWhenPropertyHasAgent() {
                // Arrange: Assign agent to property
                PropertyAgent propertyAgent = PropertyAgent.builder()
                                .property(property)
                                .agent(agent)
                                .isActive(true)
                                .build();
                propertyAgentRepository.save(propertyAgent);

                // Act: Create match
                SwipeMatch match = matchService.createMatchWithProperty(
                                landlord.getId(), tenant.getId(), property);

                // Assert: Match created successfully
                assertNotNull(match);
                assertEquals(MatchStatus.ACTIVE, match.getMatchStatus());

                // Assert: Conversation created with agent routing
                Optional<Conversation> conversationOpt = conversationRepository.findByMatchId(match.getId());
                assertTrue(conversationOpt.isPresent());

                Conversation conversation = conversationOpt.get();
                assertNotNull(conversation.getAgent());
                assertEquals(agent.getId(), conversation.getAgent().getId());
                assertEquals(agentUser.getId(), conversation.getUser1().getId());
                assertEquals(tenant.getId(), conversation.getUser2().getId());

                System.out.println("✅ Test PASSED: Match routes to agent when property has agent");
        }

        @Test
        void testMatchRoutesDirectlyWhenNoAgent() {
                // Act: Create match without agent assignment
                SwipeMatch match = matchService.createMatchWithProperty(
                                landlord.getId(), tenant.getId(), property);

                // Assert: Match created successfully
                assertNotNull(match);

                // Assert: Conversation created with direct landlord-tenant routing
                Optional<Conversation> conversationOpt = conversationRepository.findByMatchId(match.getId());
                assertTrue(conversationOpt.isPresent());

                Conversation conversation = conversationOpt.get();
                assertNull(conversation.getAgent());
                assertEquals(landlord.getId(), conversation.getUser1().getId());
                assertEquals(tenant.getId(), conversation.getUser2().getId());

                System.out.println("✅ Test PASSED: Match routes directly when no agent assigned");
        }

        @Test
        void testAppointmentLinksTenantAgentProperty() {
                // Arrange: Assign agent to property
                PropertyAgent propertyAgent = PropertyAgent.builder()
                                .property(property)
                                .agent(agent)
                                .isActive(true)
                                .build();
                propertyAgentRepository.save(propertyAgent);

                // Act: Create appointment
                LocalDate appointmentDate = LocalDate.now().plusDays(7);
                LocalTime startTime = LocalTime.of(10, 0);
                LocalTime endTime = LocalTime.of(11, 0);

                Appointment appointment = appointmentService.createAppointment(
                                tenant.getId(),
                                property.getId(),
                                appointmentDate,
                                startTime,
                                endTime,
                                "I would like to view this property",
                                null);

                // Assert: Appointment links tenant, agent, and property
                assertNotNull(appointment);
                assertEquals(tenant.getId(), appointment.getTenant().getId());
                assertEquals(agent.getId(), appointment.getAgent().getId());
                assertEquals(property.getId(), appointment.getProperty().getId());
                assertEquals(AppointmentStatus.PENDING, appointment.getStatus());

                System.out.println("✅ Test PASSED: Appointment links tenant + agent + property");
        }

        @Test
        void testConversationRepositoryAgentQueries() {
                // Arrange: Create match with agent routing
                PropertyAgent propertyAgent = PropertyAgent.builder()
                                .property(property)
                                .agent(agent)
                                .isActive(true)
                                .build();
                propertyAgentRepository.save(propertyAgent);

                // Create match (side effect: creates conversation with agent routing)
                matchService.createMatchWithProperty(landlord.getId(), tenant.getId(), property);

                // Act: Query conversations by agent
                List<Conversation> agentConversations = conversationRepository
                                .findByAgentIdOrderByLastMessageAtDesc(agent.getId());

                // Assert: Agent conversations retrieved
                assertFalse(agentConversations.isEmpty());
                assertEquals(1, agentConversations.size());
                assertEquals(agent.getId(), agentConversations.get(0).getAgent().getId());

                System.out.println("✅ Test PASSED: ConversationRepository agent queries work");
        }

        @Test
        void testBackwardCompatibilityExistingChats() {
                // Arrange: Create legacy conversation (direct landlord-tenant)
                SwipeMatch match = matchService.createMatchWithProperty(
                                landlord.getId(), tenant.getId(), property);

                // Assert: Legacy conversation still works
                Optional<Conversation> conversationOpt = conversationRepository.findByMatchId(match.getId());
                assertTrue(conversationOpt.isPresent());

                Conversation conversation = conversationOpt.get();
                assertNull(conversation.getAgent()); // No agent for legacy conversations
                assertNotNull(conversation.getUser1());
                assertNotNull(conversation.getUser2());

                // Act: Query by user ID (should work for both old and new)
                List<Conversation> userConversations = conversationRepository.findByUserId(tenant.getId());
                assertFalse(userConversations.isEmpty());

                System.out.println("✅ Test PASSED: Backward compatibility with existing chats maintained");
        }

        @Test
        void testFullWorkflowMatchToAppointment() {
                // Arrange: Assign agent to property
                PropertyAgent propertyAgent = PropertyAgent.builder()
                                .property(property)
                                .agent(agent)
                                .isActive(true)
                                .build();
                propertyAgentRepository.save(propertyAgent);

                // Step 1: Create match
                SwipeMatch match = matchService.createMatchWithProperty(
                                landlord.getId(), tenant.getId(), property);
                assertNotNull(match);

                // Step 2: Verify conversation created with agent
                Optional<Conversation> conversationOpt = conversationRepository.findByMatchId(match.getId());
                assertTrue(conversationOpt.isPresent());
                assertEquals(agent.getId(), conversationOpt.get().getAgent().getId());

                // Step 3: Create appointment
                LocalDate appointmentDate = LocalDate.now().plusDays(7);
                LocalTime startTime = LocalTime.of(14, 0);
                LocalTime endTime = LocalTime.of(15, 0);

                Appointment appointment = appointmentService.createAppointment(
                                tenant.getId(),
                                property.getId(),
                                appointmentDate,
                                startTime,
                                endTime,
                                "Looking forward to viewing",
                                match.getId());

                // Step 4: Verify appointment links correctly
                assertEquals(tenant.getId(), appointment.getTenant().getId());
                assertEquals(agent.getId(), appointment.getAgent().getId());
                assertEquals(property.getId(), appointment.getProperty().getId());
                assertEquals(match.getId(), appointment.getMatch().getId());

                // Step 5: Agent confirms appointment
                Appointment confirmed = appointmentService.confirmAppointment(
                                appointment.getId(), agentUser.getId(), "Confirmed! See you there.");
                assertEquals(AppointmentStatus.CONFIRMED, confirmed.getStatus());

                System.out.println("✅ Test PASSED: Full workflow from match to appointment works");
        }
}
