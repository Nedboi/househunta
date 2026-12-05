package com.househunt.repository;

import com.househunt.model.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing Conversation entities
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    /**
     * Find conversation by match ID
     */
    Optional<Conversation> findByMatchId(Long matchId);

    /**
     * Check if conversation exists for a match
     */
    boolean existsByMatchId(Long matchId);

    /**
     * Find conversations by agent ID (for agent chat interface)
     */
    List<Conversation> findByAgentIdOrderByLastMessageAtDesc(Long agentId);

    /**
     * Find conversations by user ID (tenant or landlord)
     */
    List<Conversation> findByUser1IdOrUser2IdOrderByLastMessageAtDesc(Long user1Id, Long user2Id);

    /**
     * Find conversations for a user (simplified method)
     */
    default List<Conversation> findByUserId(Long userId) {
        return findByUser1IdOrUser2IdOrderByLastMessageAtDesc(userId, userId);
    }

    /**
     * Find conversation by agent and tenant
     */
    Optional<Conversation> findByAgentIdAndUser1IdOrAgentIdAndUser2Id(
            Long agentId, Long user1Id, Long agentId2, Long user2Id);

    /**
     * Count active conversations for an agent
     */
    long countByAgentIdAndLastMessageAtAfter(Long agentId, LocalDateTime since);

    /**
     * Find conversations with unread messages for a user
     */
    @Query("SELECT c FROM Conversation c WHERE (c.user1.id = :userId OR c.user2.id = :userId) " +
            "AND c.lastMessageAt > c.updatedAt")
    List<Conversation> findConversationsWithUnreadMessages(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Conversation c WHERE c.user1.id = :userId OR c.user2.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Conversation c WHERE c.lastMessageAt < :cutoffDate")
    long deleteByLastMessageAtBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
}
