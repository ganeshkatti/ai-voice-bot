
package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.VoiceBotResponse;
import com.ganesh.ai_voice_bot.entity.VoiceConversation;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

public interface VoiceBotService {

    // Upload voice and generate AI response
    VoiceBotResponse processVoice(
            MultipartFile audio,
            String requestedSessionId
    );

    // Get generated audio file path
    Path getAudioPath(String fileName);

    // Get conversation history by session ID
    List<VoiceConversation> getHistory(String sessionId);

    // Get all voice conversations
    List<VoiceConversation> getAllHistory();
}
