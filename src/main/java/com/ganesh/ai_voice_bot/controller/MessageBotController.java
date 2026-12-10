package com.ganesh.ai_voice_bot.controller;

import com.ganesh.ai_voice_bot.dto.MessageBotRequest;
import com.ganesh.ai_voice_bot.dto.MessageBotResponse;
import com.ganesh.ai_voice_bot.entity.MessageConversation;
import com.ganesh.ai_voice_bot.service.MessageBotService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
public class MessageBotController {

    private final MessageBotService messageBotService;

    public MessageBotController(
            MessageBotService messageBotService) {

        this.messageBotService = messageBotService;
    }

    // 1. SEND MESSAGE AND GET AI REPLY

    @PostMapping("/ask")
    public ResponseEntity<MessageBotResponse> sendMessage(
            @RequestBody MessageBotRequest request) {

        MessageBotResponse response =
                messageBotService.sendMessage(request);

        return ResponseEntity.ok(response);
    }

    // 2. GET SESSION CONVERSATION HISTORY

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<MessageConversation>> getHistory(
            @PathVariable String sessionId) {

        return ResponseEntity.ok(
                messageBotService.getHistory(sessionId)
        );
    }

    // 3. GET ALL CONVERSATIONS

    @GetMapping("/history")
    public ResponseEntity<List<MessageConversation>> getAllHistory() {

        return ResponseEntity.ok(
                messageBotService.getAllHistory()
        );
    }

    // 4. DELETE ONE CONVERSATION

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteConversation(
            @PathVariable Long id) {

        messageBotService.deleteConversation(id);

        return ResponseEntity.ok(
                Map.of(
                        "status", "success",
                        "message", "Conversation deleted successfully",
                        "id", id
                )
        );
    }

    // 5. DELETE ALL CONVERSATIONS OF A SESSION

    @DeleteMapping("/delete/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> deleteSessionHistory(
            @PathVariable String sessionId) {

        messageBotService.deleteSessionHistory(sessionId);

        return ResponseEntity.ok(
                Map.of(
                        "status", "success",
                        "message", "Session history deleted successfully",
                        "sessionId", sessionId
                )
        );
    }
}
