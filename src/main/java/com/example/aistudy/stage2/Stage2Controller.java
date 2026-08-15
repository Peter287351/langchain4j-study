package com.example.aistudy.stage2;

import dev.langchain4j.data.message.ChatMessage;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stage2")
public class Stage2Controller {

    private final MemoryAssistant assistant;
    private final InMemoryChatMemoryProvider memoryProvider;

    public Stage2Controller(MemoryAssistant assistant, InMemoryChatMemoryProvider memoryProvider) {
        this.assistant = assistant;
        this.memoryProvider = memoryProvider;
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam String sessionId,
            @RequestParam String message) {
        return assistant.chat(sessionId, message);
    }

    @GetMapping("/history")
    public List<ChatMessage> history(@RequestParam String sessionId) {
        return memoryProvider.messages(sessionId);
    }

    @DeleteMapping("/memory")
    public String clear(@RequestParam String sessionId) {
        memoryProvider.clear(sessionId);
        return "memory cleared";
    }
}
