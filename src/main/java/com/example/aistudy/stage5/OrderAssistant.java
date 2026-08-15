package com.example.aistudy.stage5;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        tools = "orderTools")
public interface OrderAssistant {

    @SystemMessage("""
            你是订单客服助手。

            只有用户明确给出订单号时，才调用 getOrderStatus 工具。
            如果用户没有给出订单号，先询问订单号，不要猜测。
            获得工具结果后，用自然语言回复用户。
            """)
    String chat(@UserMessage String userMessage);
}
