package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.MessageBotRequest;
import com.ganesh.ai_voice_bot.dto.MessageBotResponse;
import com.ganesh.ai_voice_bot.entity.MessageConversation;
import com.ganesh.ai_voice_bot.repository.MessageConversationRepository;
import com.ganesh.ai_voice_bot.service.LocalAIService;
import com.ganesh.ai_voice_bot.service.MessageBotService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MessageBotServiceImpl implements MessageBotService {

    private final LocalAIService localAIService;

    private final MessageConversationRepository repository;

    public MessageBotServiceImpl(
            LocalAIService localAIService,
            MessageConversationRepository repository) {

        this.localAIService = localAIService;
        this.repository = repository;
    }

    // SEND MESSAGE AND GET AI REPLY

    @Override
    @Transactional
    public MessageBotResponse sendMessage(MessageBotRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request body is required"
            );
        }

        if (request.message() == null
                || request.message().isBlank()) {

            throw new IllegalArgumentException(
                    "Message is required"
            );
        }

        if (request.message().length() > 10000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 10000 characters"
            );
        }

        // Generate or reuse session ID

        String sessionId =
                request.sessionId() == null
                        || request.sessionId().isBlank()
                        ? UUID.randomUUID().toString()
                        : request.sessionId().trim();

        // Get user message

        String userMessage = request.message().trim();

        // Generate AI reply using Ollama

        String aiReply =
                localAIService.generateAIReply(userMessage);

        // Save conversation in MySQL

        MessageConversation conversation =
                new MessageConversation();

        conversation.setSessionId(sessionId);
        conversation.setUserMessage(userMessage);
        conversation.setAiReply(aiReply);

        MessageConversation saved =
                repository.save(conversation);

        // Return API response

        return new MessageBotResponse(
                saved.getId(),
                saved.getSessionId(),
                saved.getUserMessage(),
                saved.getAiReply(),
                saved.getCreatedAt()
        );
    }

    // GET SESSION HISTORY

    @Override
    public List<MessageConversation> getHistory(String sessionId) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Session ID is required"
            );
        }

        return repository.findBySessionIdOrderByCreatedAtAsc(
                sessionId.trim()
        );
    }

    // GET ALL CONVERSATIONS

    @Override
    public List<MessageConversation> getAllHistory() {

        return repository.findAll();
    }

    // DELETE ONE CONVERSATION

    @Override
    @Transactional
    public void deleteConversation(Long id) {

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Conversation not found with ID: " + id
            );
        }

        repository.deleteById(id);
    }

    // DELETE ALL CONVERSATIONS OF ONE SESSION

    @Override
    @Transactional
    public void deleteSessionHistory(String sessionId) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Session ID is required"
            );
        }

        List<MessageConversation> conversations =
                repository.findBySessionIdOrderByCreatedAtAsc(
                        sessionId.trim()
                );

        if (conversations.isEmpty()) {
            throw new IllegalArgumentException(
                    "No conversations found for session: " + sessionId
            );
        }

        repository.deleteAll(conversations);
    }
}
