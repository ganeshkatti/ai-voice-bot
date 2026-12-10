package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.AiAudioReply;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class LocalAIServiceImpl implements LocalAIService {

    private final RestClient whisperClient;
    private final RestClient ollamaClient;

    @Value("${voicebot.piper.executable}")
    private String piperExecutable;

    @Value("${voicebot.piper.model}")
    private String piperModel;

    public LocalAIServiceImpl(
            @Value("${voicebot.whisper.url}") String whisperUrl,
            @Value("${voicebot.ollama.url}") String ollamaUrl) {

        this.whisperClient = RestClient.builder()
                .baseUrl(whisperUrl)
                .build();

        this.ollamaClient = RestClient.builder()
                .baseUrl(ollamaUrl)
                .build();
    }

    // STEP 1: VOICE TO TEXT USING WHISPER

    @Override
    public String transcribeAudio(MultipartFile audio) {

        try {

            ByteArrayResource fileResource =
                    new ByteArrayResource(audio.getBytes()) {

                        @Override
                        public String getFilename() {
                            return audio.getOriginalFilename() != null
                                    ? audio.getOriginalFilename()
                                    : "voice.wav";
                        }
                    };

            MultiValueMap<String, Object> body =
                    new LinkedMultiValueMap<>();

            body.add("file", fileResource);
            body.add("response_format", "json");

            Map<?, ?> response = whisperClient.post()
                    .uri("/inference")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null || response.get("text") == null) {
                throw new RuntimeException(
                        "Whisper returned an empty transcription"
                );
            }

            return response.get("text").toString().trim();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Whisper transcription failed: "
                            + e.getMessage(), e
            );
        }
    }

    // STEP 2: GENERATE AI TEXT USING OLLAMA

    @Override
    public String generateAIReply(String userSpeech) {

        try {

            Map<String, Object> systemMessage = Map.of(
                    "role", "system",
                    "content",
                    """
                    You are Ganesh's personal AI assistant.

                    Speak naturally in English.
                    Be friendly, polite and helpful.
                    Give clear and accurate answers.
                    Keep answers reasonably short.
                    Understand the user's questions and answer directly.
                    Never pretend to be Ganesh himself.
                    """
            );

            Map<String, Object> userMessage = Map.of(
                    "role", "user",
                    "content", userSpeech
            );

            // Same request structure as Postman

            Map<String, Object> request = Map.of(
                    "model", "llama3.2:1b",
                    "stream", false,
                    "messages", List.of(
                            systemMessage,
                            userMessage
                    )
            );

            Map<?, ?> response = ollamaClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            if (response == null || response.get("message") == null) {
                throw new RuntimeException(
                        "Ollama returned an empty response"
                );
            }

            Map<?, ?> message =
                    (Map<?, ?>) response.get("message");

            Object content = message.get("content");

            if (content == null || content.toString().isBlank()) {
                throw new RuntimeException(
                        "Ollama generated an empty reply"
                );
            }

            return content.toString().trim();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Ollama response generation failed: "
                            + e.getMessage(), e
            );
        }
    }

    // STEP 3: CONVERT AI TEXT TO WAV USING PIPER

    @Override
    public byte[] generateSpeech(String replyText) {

        Path tempAudio = null;
        Path tempError = null;
        Process process = null;

        try {

            tempAudio = Files.createTempFile(
                    "voice-reply-", ".wav"
            );

            tempError = Files.createTempFile(
                    "piper-error-", ".log"
            );

            ProcessBuilder processBuilder = new ProcessBuilder(
                    piperExecutable,
                    "--model",
                    piperModel,
                    "--output_file",
                    tempAudio.toString()
            );

            processBuilder.redirectOutput(
                    ProcessBuilder.Redirect.DISCARD
            );

            processBuilder.redirectError(tempError.toFile());

            process = processBuilder.start();

            // Send AI reply text to Piper

            try (var outputStream = process.getOutputStream()) {

                outputStream.write(
                        replyText.getBytes(StandardCharsets.UTF_8)
                );

                outputStream.write(
                        System.lineSeparator().getBytes(
                                StandardCharsets.UTF_8
                        )
                );
            }

            boolean completed = process.waitFor(
                    60, TimeUnit.SECONDS
            );

            if (!completed) {

                process.destroyForcibly();

                throw new RuntimeException(
                        "Piper TTS timed out"
                );
            }

            if (process.exitValue() != 0) {

                String error = Files.readString(
                        tempError,
                        StandardCharsets.UTF_8
                );

                throw new RuntimeException(
                        "Piper TTS failed: " + error
                );
            }

            if (!Files.exists(tempAudio)
                    || Files.size(tempAudio) == 0) {

                throw new RuntimeException(
                        "Piper did not generate an audio file"
                );
            }

            return Files.readAllBytes(tempAudio);

        } catch (Exception e) {

            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }

            throw new RuntimeException(
                    "Piper speech generation failed: "
                            + e.getMessage(), e
            );

        } finally {

            try {

                if (tempAudio != null) {
                    Files.deleteIfExists(tempAudio);
                }

                if (tempError != null) {
                    Files.deleteIfExists(tempError);
                }

            } catch (Exception ignored) {
                // Temporary file cleanup
            }
        }
    }

    // COMPLETE AI RESPONSE

    @Override
    public AiAudioReply generateAIReplyWithAudio(String userSpeech) {

        String replyText = generateAIReply(userSpeech);

        byte[] audioBytes = generateSpeech(replyText);

        return new AiAudioReply(replyText, audioBytes);
    }
}
