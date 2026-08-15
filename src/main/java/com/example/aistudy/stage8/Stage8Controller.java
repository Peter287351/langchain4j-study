package com.example.aistudy.stage8;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stage8")
public class Stage8Controller {

    private final CapstoneAssistant assistant;

    public Stage8Controller(CapstoneAssistant assistant) {
        this.assistant = assistant;
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam String sessionId,
            @RequestParam String message) {
        return assistant.chat(sessionId, message);
    }
}
