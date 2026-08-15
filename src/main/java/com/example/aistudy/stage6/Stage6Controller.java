package com.example.aistudy.stage6;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.service.TokenStream;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/stage6")
public class Stage6Controller {

    private final StreamingAssistant assistant;
    private final StreamingChatModel streamingChatModel;

    public Stage6Controller(
            StreamingAssistant assistant,
            StreamingChatModel streamingChatModel) {
        this.assistant = assistant;
        this.streamingChatModel = streamingChatModel;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message) {
        return Flux.create(emitter -> {
            TokenStream tokenStream = assistant.stream(message);
            tokenStream.onPartialResponse(emitter::next)
                    .onCompleteResponse(response -> emitter.complete())
                    .onError(emitter::error)
                    .start();
        });
    }

    @GetMapping(value = "/stream-low-level", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamLowLevel(@RequestParam String message) {
        return Flux.create(emitter -> streamingChatModel.chat(message, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String partialResponse) {
                emitter.next(partialResponse);
            }

            @Override
            public void onCompleteResponse(ChatResponse completeResponse) {
                emitter.complete();
            }

            @Override
            public void onError(Throwable error) {
                emitter.error(error);
            }
        }));
    }
}
