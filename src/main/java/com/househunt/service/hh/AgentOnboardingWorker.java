package com.househunt.service.hh;

import com.househunt.model.entity.hh.AgentAcquisition;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.model.enums.UserRole;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.User;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.UserRepository;
import com.househunt.repository.hh.AiProcessingJobRepository;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.repository.hh.AgentAcquisitionRepository;
import com.househunt.repository.hh.IncomingMessageRepository;
import com.househunt.service.AgentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgentOnboardingWorker {

    private final IncomingMessageRepository messageRepository;
    private final AgentAcquisitionRepository agentAcquisitionRepository;
    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final AgentService agentService;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    @Autowired
    private ObjectProvider<AiOrchestrator> orchestratorProvider;
    private final PhoneUtils phoneUtils;
    private final SecureRandom secureRandom = new SecureRandom();

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        IncomingMessage message = messageRepository.findById(job.getIncomingMessageId())
                .orElseThrow(() -> new RuntimeException("Message not found: " + job.getIncomingMessageId()));

        try {
            String normalizedPhone = phoneUtils.normalizeToE164(message.getSenderPhoneE164());
            final String phoneE164 = normalizedPhone != null ? normalizedPhone : message.getSenderPhoneE164();

            AgentAcquisition acquisition = agentAcquisitionRepository.findByWhatsappNumberE164(phoneE164)
                    .orElse(null);

            if (acquisition == null) {
                acquisition = createNewAgentAcquisition(phoneE164, message);
            } else {
                acquisition.setLastMessageAt(message.getMessageTimestamp());
                agentAcquisitionRepository.save(acquisition);
            }

            AgentAcquisition finalAcquisition = acquisition;
            agentRepository.findByUserId(finalAcquisition.getUser().getId())
                    .ifPresentOrElse(
                            existingAgent -> {
                                log.info("Found existing agent for phone {}: agent ID {}", phoneE164, existingAgent.getId());
                            },
                            () -> {
                                try {
                                    createAgentProfile(finalAcquisition);
                                } catch (Exception e) {
                                    log.warn("Could not create agent profile for acquisition {}: {}", finalAcquisition.getId(), e.getMessage());
                                }
                            }
                    );

            message.setProcessingStatus(ProcessingStatus.AGENT_ONBOARDED);
            messageRepository.save(message);

            orchestratorProvider.getObject().enqueueExtractionJob(message.getId(), acquisition.getId());

            workerLogRepository.save(com.househunt.model.entity.hh.AiWorkerLog.builder()
                    .workerName("AgentOnboardingWorker")
                    .jobId(job.getId())
                    .status(com.househunt.model.entity.hh.AiWorkerLog.LogStatus.SUCCESS)
                    .message("Agent acquisition processed: " + acquisition.getUsername())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

        } catch (Exception e) {
            log.error("Agent onboarding failed for message {}: {}", message.getId(), e.getMessage(), e);
            workerLogRepository.save(com.househunt.model.entity.hh.AiWorkerLog.builder()
                    .workerName("AgentOnboardingWorker")
                    .jobId(job.getId())
                    .status(com.househunt.model.entity.hh.AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("Agent onboarding failed", e);
        }
    }

    private AgentAcquisition createNewAgentAcquisition(String phoneE164, IncomingMessage message) {
        String basePhone = phoneE164 != null ? phoneE164.replace("+", "").replaceAll("[^0-9]", "") : "unknown";
        String email = basePhone + "@agent.househunt.ai";

        String existingEmails = email;
        int suffix = 0;
        while (userRepository.findByEmail(existingEmails).isPresent()) {
            existingEmails = basePhone + suffix + "@agent.househunt.ai";
            suffix++;
        }

        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String activationToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        String username = "agent_" + basePhone.substring(Math.max(0, basePhone.length() - 8));

        User user = User.builder()
                .email(existingEmails)
                .passwordHash(secureRandomTokenPassword())
                .role(UserRole.AGENT)
                .isActive(true)
                .whatsappNumber(phoneE164)
                .build();
        user = userRepository.save(user);

        AgentAcquisition acquisition = AgentAcquisition.builder()
                .user(user)
                .whatsappNumberE164(phoneE164)
                .username(username)
                .email(existingEmails)
                .acquisitionSource(AgentAcquisition.AcquisitionOrigin.WHATSAPP)
                .firstSeenAt(message.getMessageTimestamp())
                .lastMessageAt(message.getMessageTimestamp())
                .accountStatus(AgentAcquisition.AccountStatus.PROVISIONED)
                .activationToken(activationToken)
                .activationExpiresAt(LocalDateTime.now().plusHours(72))
                .invitedVia(AgentAcquisition.InvitedVia.ADMIN_QUEUE)
                .build();

        return agentAcquisitionRepository.save(acquisition);
    }

    private String secureRandomTokenPassword() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void createAgentProfile(AgentAcquisition acquisition) {
        String[] parts = {
                "WhatsApp Agent " + (acquisition.getWhatsappNumberE164() != null ?
                        acquisition.getWhatsappNumberE164().replace("+", "") : "unknown")
        };
        String displayName = parts[0];

        Agent agent = Agent.builder()
                .user(acquisition.getUser())
                .firstName(displayName)
                .lastName("")
                .phone(acquisition.getWhatsappNumberE164())
                .isActive(true)
                .isVerified(false)
                .maxProperties(10)
                .maxAppointmentsPerDay(8)
                .build();

        agent = agentRepository.save(agent);
        acquisition.setAgent(agent);
        agentAcquisitionRepository.save(acquisition);
    }
}
