package com.example.aistudy.stage6;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.chat.response.ChatResponseMetadata;
import dev.langchain4j.model.output.TokenUsage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class TimingTokenUsageListener implements ChatModelListener {

    private static final Logger log = LoggerFactory.getLogger(TimingTokenUsageListener.class);
    private static final String START_NANOS = "startNanos";

    @Override
    public void onRequest(ChatModelRequestContext requestContext) {
        requestContext.attributes().put(START_NANOS, System.nanoTime());
        log.info(
                "[chat-request] provider={} messageCount={}",
                requestContext.modelProvider(),
                requestContext.chatRequest().messages().size());
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
        long elapsedMillis = elapsedMillis(responseContext.attributes().get(START_NANOS));
        TokenUsage usage = Optional.ofNullable(responseContext.chatResponse().metadata())
                .map(ChatResponseMetadata::tokenUsage)
                .orElse(null);

        log.info(
                "[chat-response] elapsedMs={} inputTokens={} outputTokens={} totalTokens={}",
                elapsedMillis,
                usage == null ? null : usage.inputTokenCount(),
                usage == null ? null : usage.outputTokenCount(),
                usage == null ? null : usage.totalTokenCount());
    }

    @Override
    public void onError(ChatModelErrorContext errorContext) {
        long elapsedMillis = elapsedMillis(errorContext.attributes().get(START_NANOS));
        log.error("[chat-error] elapsedMs={} message={}", elapsedMillis, errorContext.error().getMessage());
    }

    private long elapsedMillis(Object startNanos) {
        if (!(startNanos instanceof Long start)) {
            return 0;
        }
        return Duration.ofNanos(System.nanoTime() - start).toMillis();
    }
}
