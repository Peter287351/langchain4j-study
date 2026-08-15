package com.example.aistudy.stage4;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService(
        wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        contentRetriever = "companyPolicyContentRetriever")
public interface RagAssistant {

    @SystemMessage("""
            你是公司制度问答助手。

            1. 只能根据提供的检索资料回答，不要使用资料以外的编造信息。
            2. 如果资料不足以回答，请明确说明“当前知识库中没有找到相关制度”。
            3. 回答要包含适用条件、金额、期限等关键信息。
            """)
    String ask(@UserMessage String question);
}
