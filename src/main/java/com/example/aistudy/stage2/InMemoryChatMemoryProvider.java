package com.example.aistudy.stage2;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component("windowChatMemoryProvider")
public class InMemoryChatMemoryProvider implements ChatMemoryProvider {

    private final Map<Object, ChatMemory> memories = new ConcurrentHashMap<>();

    @Override
    public ChatMemory get(Object memoryId) {
        return memories.computeIfAbsent(memoryId, id -> MessageWindowChatMemory.builder()
                .id(id)
                .maxMessages(10)
                .build());
    }

    public List<ChatMessage> messages(String sessionId) {
        ChatMemory memory = memories.get(sessionId);
        return memory == null ? List.of() : memory.messages();
    }

    public void clear(String sessionId) {
        memories.remove(sessionId);
    }
}
