package com.ganesh.ai_voice_bot.dto;

import java.time.LocalDateTime;

public record VoiceBotResponse(
        Long conversationId,
        String sessionId,
        String userSpeech,
        String aiReply,
        String audioUrl,
        LocalDateTime createdAt
) {
}
