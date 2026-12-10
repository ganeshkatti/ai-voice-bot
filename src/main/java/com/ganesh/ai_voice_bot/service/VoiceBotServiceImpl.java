package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.AiAudioReply;
import com.ganesh.ai_voice_bot.dto.VoiceBotResponse;
import com.ganesh.ai_voice_bot.entity.VoiceConversation;
import com.ganesh.ai_voice_bot.repository.VoiceConversationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class VoiceBotServiceImpl implements VoiceBotService {

    private final LocalAIService localAIService;

    private final VoiceConversationRepository repository;

    private final Path audioDirectory =
            Paths.get("uploads/voice-replies")
                    .toAbsolutePath()
                    .normalize();

    public VoiceBotServiceImpl(
            LocalAIService localAIService,
            VoiceConversationRepository repository) {

        this.localAIService = localAIService;
        this.repository = repository;
    }

    // 1. PROCESS COMPLETE VOICE REQUEST

    @Override
    @Transactional
    public VoiceBotResponse processVoice(
            MultipartFile audio,
            String requestedSessionId) {

        Path savedAudioPath = null;

        try {

            // Validate audio

            if (audio == null || audio.isEmpty()) {
                throw new IllegalArgumentException(
                        "Audio file is required"
                );
            }

            if (audio.getSize() > 25L * 1024 * 1024) {
                throw new IllegalArgumentException(
                        "Audio file cannot exceed 25 MB"
                );
            }

            // Generate or reuse session ID

            String sessionId =
                    requestedSessionId == null
                            || requestedSessionId.isBlank()
                            ? UUID.randomUUID().toString()
                            : requestedSessionId.trim();

            // STEP 1: Voice to text using Whisper

            String userSpeech =
                    localAIService.transcribeAudio(audio);

            if (userSpeech == null || userSpeech.isBlank()) {
                throw new RuntimeException(
                        "No speech detected in audio"
                );
            }

            // STEP 2: Generate AI reply and audio

            AiAudioReply aiReply =
                    localAIService.generateAIReplyWithAudio(
                            userSpeech
                    );

            // STEP 3: Save generated WAV audio

            String audioFileName =
                    UUID.randomUUID() + ".wav";

            Files.createDirectories(audioDirectory);

            savedAudioPath =
                    audioDirectory.resolve(audioFileName)
                            .normalize();

            if (!savedAudioPath.startsWith(audioDirectory)) {
                throw new SecurityException(
                        "Invalid audio file path"
                );
            }

            Files.write(
                    savedAudioPath,
                    aiReply.audioBytes()
            );

            // STEP 4: Save conversation in MySQL

            VoiceConversation conversation =
                    new VoiceConversation();

            conversation.setSessionId(sessionId);
            conversation.setUserSpeech(userSpeech);
            conversation.setAiReply(aiReply.text());
            conversation.setAudioFileName(audioFileName);

            VoiceConversation saved =
                    repository.save(conversation);

            // STEP 5: Return API response

            String audioUrl =
                    "/api/voice/audio/" + audioFileName;

            return new VoiceBotResponse(
                    saved.getId(),
                    sessionId,
                    userSpeech,
                    aiReply.text(),
                    audioUrl,
                    saved.getCreatedAt()
            );

        } catch (IOException e) {

            // Remove generated file if saving or processing fails

            if (savedAudioPath != null) {
                try {
                    Files.deleteIfExists(savedAudioPath);
                } catch (IOException ignored) {
                    // Cleanup failure
                }
            }

            throw new RuntimeException(
                    "Unable to save generated audio: "
                            + e.getMessage(), e
            );
        }
    }

    // 2. GET GENERATED AUDIO FILE

    @Override
    public Path getAudioPath(String fileName) {

        Path audioPath =
                audioDirectory.resolve(fileName).normalize();

        if (!audioPath.startsWith(audioDirectory)
                || !Files.isRegularFile(audioPath)) {

            throw new RuntimeException(
                    "Audio file not found"
            );
        }

        return audioPath;
    }

    // 3. GET SESSION HISTORY

    @Override
    public List<VoiceConversation> getHistory(
            String sessionId) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Session ID is required"
            );
        }

        return repository.findBySessionIdOrderByCreatedAtAsc(
                sessionId.trim()
        );
    }

    // 4. GET ALL VOICE CONVERSATIONS

    @Override
    public List<VoiceConversation> getAllHistory() {

        return repository.findAll();
    }
}
