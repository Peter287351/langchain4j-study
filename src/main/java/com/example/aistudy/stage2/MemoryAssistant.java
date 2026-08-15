package com.example.aistudy.stage2;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        chatMemoryProvider = "windowChatMemoryProvider")
public interface MemoryAssistant {

    String chat(@MemoryId String sessionId, @UserMessage String userMessage);
}
