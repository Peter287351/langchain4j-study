package com.example.aistudy.stage0;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stage0")
public class Stage0Controller {

    private final ChatModel chatModel;

    public Stage0Controller(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        ChatRequest request = ChatRequest.builder()
                .messages(UserMessage.from(message))
                .build();

        ChatResponse response = chatModel.chat(request);
        return response.aiMessage().text();
    }
}
