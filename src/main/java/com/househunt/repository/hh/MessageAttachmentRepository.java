package com.househunt.repository.hh;

import com.househunt.model.entity.hh.MessageAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment, Long> {
    List<MessageAttachment> findByIncomingMessageId(Long incomingMessageId);
    boolean existsByIncomingMessageIdAndSha256Hash(Long incomingMessageId, String sha256Hash);
}
