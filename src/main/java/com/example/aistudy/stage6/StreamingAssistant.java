package com.example.aistudy.stage6;

import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "openAiStreamingChatModel")
public interface StreamingAssistant {

    TokenStream stream(@UserMessage String userMessage);
}
