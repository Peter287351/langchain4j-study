package com.example.aistudy.stage7;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stage7")
public class Stage7Controller {

    private final TravelAssistant assistant;

    public Stage7Controller(TravelAssistant assistant) {
        this.assistant = assistant;
    }

    @GetMapping("/plan")
    public String plan(@RequestParam String message) {
        return assistant.plan(message);
    }
}
