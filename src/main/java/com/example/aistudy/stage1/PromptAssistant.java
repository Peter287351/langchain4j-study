package com.example.aistudy.stage1;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT, chatModel = "openAiChatModel")
public interface PromptAssistant {

    @SystemMessage(fromResource = "/prompts/stage1-system-message.txt")
    String chat(@UserMessage String userMessage);
}
