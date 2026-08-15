package com.example.aistudy.stage1;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.input.PromptTemplate;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/stage1")
public class Stage1Controller {

    private final PromptAssistant assistant;
    private final ChatModel chatModel;
    private final Resource systemMessage;
    private final Resource userTemplate;

    public Stage1Controller(
            PromptAssistant assistant,
            ChatModel chatModel,
            @org.springframework.beans.factory.annotation.Value("classpath:prompts/stage1-system-message.txt")
            Resource systemMessage,
            @org.springframework.beans.factory.annotation.Value("classpath:prompts/stage1-user-template.txt")
            Resource userTemplate) {
        this.assistant = assistant;
        this.chatModel = chatModel;
        this.systemMessage = systemMessage;
        this.userTemplate = userTemplate;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return assistant.chat(message);
    }

    @GetMapping("/template")
    public String lowLevelTemplate(
            @RequestParam String topic,
            @RequestParam(defaultValue = "理解这个概念并能修改示例") String goal) throws Exception {
        String userPrompt = PromptTemplate.from(userTemplate.getContentAsString(StandardCharsets.UTF_8))
                .apply(Map.of("topic", topic, "goal", goal))
                .text();

        ChatRequest request = ChatRequest.builder()
                .messages(
                        SystemMessage.from(systemMessage.getContentAsString(StandardCharsets.UTF_8)),
                        UserMessage.from(userPrompt))
                .build();

        return chatModel.chat(request).aiMessage().text();
    }
}
