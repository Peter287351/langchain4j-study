package com.example.aistudy.stage4;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stage4")
public class Stage4Controller {

    private final RagAssistant assistant;
    private final ContentRetriever contentRetriever;

    public Stage4Controller(RagAssistant assistant, ContentRetriever contentRetriever) {
        this.assistant = assistant;
        this.contentRetriever = contentRetriever;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        return assistant.ask(question);
    }

    @GetMapping("/sources")
    public List<String> sources(@RequestParam String question) {
        return contentRetriever.retrieve(Query.from(question))
                .stream()
                .map(Content::textSegment)
                .map(segment -> segment.text())
                .toList();
    }
}
