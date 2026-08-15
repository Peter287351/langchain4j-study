package com.example.aistudy.stage8;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        chatMemoryProvider = "windowChatMemoryProvider",
        contentRetriever = "companyPolicyContentRetriever",
        tools = "orderTools")
public interface CapstoneAssistant {

    @SystemMessage("""
            你是企业内部综合助手。

            1. 涉及公司制度时，优先依据检索资料回答。
            2. 用户询问订单状态且给出了订单号时，调用订单工具。
            3. 缺少关键参数时先询问，不要猜测。
            4. 记住当前会话已经提供过的信息，避免重复提问。
            """)
    String chat(@MemoryId String sessionId, @UserMessage String userMessage);
}
