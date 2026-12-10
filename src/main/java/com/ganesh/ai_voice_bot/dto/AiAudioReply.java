
package com.ganesh.ai_voice_bot.dto;

public record AiAudioReply(
        String text,
        byte[] audioBytes
) {
}
