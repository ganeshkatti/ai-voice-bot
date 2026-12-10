
package com.ganesh.ai_voice_bot.service;

import com.ganesh.ai_voice_bot.dto.MessageBotRequest;
import com.ganesh.ai_voice_bot.dto.MessageBotResponse;
import com.ganesh.ai_voice_bot.entity.MessageConversation;

import java.util.List;

public interface MessageBotService {

    MessageBotResponse sendMessage(MessageBotRequest request);

    List<MessageConversation> getHistory(String sessionId);

    List<MessageConversation> getAllHistory();

    void deleteConversation(Long id);

    void deleteSessionHistory(String sessionId);
}
