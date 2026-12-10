package com.ganesh.ai_voice_bot.repository;

import com.ganesh.ai_voice_bot.entity.VoiceConversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoiceConversationRepository
        extends JpaRepository<VoiceConversation, Long> {

    List<VoiceConversation>
    findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
