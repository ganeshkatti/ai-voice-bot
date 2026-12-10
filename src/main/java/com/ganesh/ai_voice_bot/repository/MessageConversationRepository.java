
package com.ganesh.ai_voice_bot.repository;

import com.ganesh.ai_voice_bot.entity.MessageConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageConversationRepository
        extends JpaRepository<MessageConversation, Long> {

    List<MessageConversation>
    findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
