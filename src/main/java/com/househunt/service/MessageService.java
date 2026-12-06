package com.househunt.service;

import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Conversation;
import com.househunt.model.entity.Message;
import com.househunt.model.entity.User;
import com.househunt.repository.ConversationRepository;
import com.househunt.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Minimal messaging send path. Persists messages and publishes
 * {@code MessageSentEvent} so the WhatsApp engine notifies the recipient.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final EventPublisherService eventPublisherService;

    @Transactional
    public Message sendText(Long conversationId, Long senderId, String content) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        ensureParticipant(conversation, senderId);

        Message message = messageRepository.save(Message.builder()
                .conversation(conversation)
                .sender(User.builder().id(senderId).build())
                .content(content)
                .messageType(Message.MessageType.TEXT)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build());

        conversation.setLastMessageAt(LocalDateTime.now());
        conversation.setLastMessagePreview(content.length() > 80 ? content.substring(0, 80) : content);
        conversationRepository.save(conversation);

        Long receiverId = receiverOf(conversation, senderId);
        if (receiverId != null) {
            try {
                eventPublisherService.publishMessageSent(senderId, receiverId, content, conversationId,
                        "A HouseHunta user");
            } catch (Exception e) {
                log.debug("Message event publish skipped: {}", e.getMessage());
            }
        }
        return message;
    }

    @Transactional(readOnly = true)
    public List<Message> list(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        ensureParticipant(conversation, userId);
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    private void ensureParticipant(Conversation c, Long userId) {
        boolean participant = userId.equals(c.getUser1().getId())
                || userId.equals(c.getUser2().getId())
                || (c.getAgent() != null && c.getAgent().getUser() != null
                        && userId.equals(c.getAgent().getUser().getId()));
        if (!participant)
            throw new AccessDeniedException("You are not a participant of this conversation");
    }

    private Long receiverOf(Conversation c, Long senderId) {
        if (senderId.equals(c.getUser1().getId()))
            return c.getUser2().getId();
        if (senderId.equals(c.getUser2().getId()))
            return c.getUser1().getId();
        // sender is the agent → notify the non-agent user
        return c.getUser1() != null ? c.getUser1().getId() : null;
    }
}