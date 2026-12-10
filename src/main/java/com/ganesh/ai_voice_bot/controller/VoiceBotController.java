
package com.ganesh.ai_voice_bot.controller;

import com.ganesh.ai_voice_bot.dto.VoiceBotResponse;
import com.ganesh.ai_voice_bot.entity.VoiceConversation;
import com.ganesh.ai_voice_bot.service.VoiceBotService;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/voice")
public class VoiceBotController {

    private final VoiceBotService voiceBotService;

    public VoiceBotController(
            VoiceBotService voiceBotService) {

        this.voiceBotService = voiceBotService;
    }

    // 1. UPLOAD VOICE AND GET AI REPLY

    @PostMapping(
            value = "/ask",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<VoiceBotResponse> askVoice(

            @RequestParam("audio") MultipartFile audio,

            @RequestParam(
                    value = "sessionId",
                    required = false
            ) String sessionId) {

        if (audio == null || audio.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload an audio file"
            );
        }

        if (audio.getSize() > 25L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Audio file cannot exceed 25 MB"
            );
        }

        VoiceBotResponse response =
                voiceBotService.processVoice(
                        audio,
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // 2. PLAY AI GENERATED AUDIO

    @GetMapping(
            value = "/audio/{fileName}",
            produces = "audio/wav"
    )
    public ResponseEntity<Resource> getAudio(
            @PathVariable String fileName) {

        // Only allow generated UUID WAV filenames

        if (!fileName.matches(
                "[a-fA-F0-9-]{36}\\.wav")) {

            throw new IllegalArgumentException(
                    "Invalid audio filename"
            );
        }

        Resource resource = new FileSystemResource(
                voiceBotService.getAudioPath(fileName)
        );

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType("audio/wav")
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fileName + "\""
                )
                .body(resource);
    }

    // 3. GET SESSION CONVERSATION HISTORY

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<VoiceConversation>> getHistory(
            @PathVariable String sessionId) {

        return ResponseEntity.ok(
                voiceBotService.getHistory(sessionId)
        );
    }

    // 4. GET ALL VOICE CONVERSATIONS

    @GetMapping("/history")
    public ResponseEntity<List<VoiceConversation>> getAllHistory() {

        return ResponseEntity.ok(
                voiceBotService.getAllHistory()
        );
    }
}
