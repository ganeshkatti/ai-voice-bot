package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.AiAudioReply;
import org.springframework.web.multipart.MultipartFile;

public interface LocalAIService {

    String transcribeAudio(MultipartFile audio);

    String generateAIReply(String userSpeech);

    byte[] generateSpeech(String replyText);

    AiAudioReply generateAIReplyWithAudio(String userSpeech);
}