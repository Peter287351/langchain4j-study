package com.example.aistudy.stage7;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        tools = "travelTools")
public interface TravelAssistant {

    @InputGuardrails(ProfanityInputGuardrail.class)
    @OutputGuardrails(HotelTermOutputGuardrail.class)
    String plan(@UserMessage String travelRequest);
}
