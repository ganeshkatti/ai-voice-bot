
package com.ganesh.ai_voice_bot.dto;

import java.time.LocalDateTime;

public record MessageBotResponse(
        Long id,
        String sessionId,
        String userMessage,
        String aiReply,
        LocalDateTime createdAt
) {
}
