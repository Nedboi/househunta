package com.househunt.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event fired when a new message is sent in a conversation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageSentEvent {

    private Long senderId;

    private Long receiverId;

    private String message;

    private Long conversationId;

    private String senderName;
}