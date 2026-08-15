# 05 阶段 2：对话记忆

## 目标

理解多轮对话为什么需要额外管理上下文，并实现按 `sessionId` 隔离的滑动窗口记忆。

## 运行

```powershell
$base = 'http://localhost:8080/api/stage2/chat?sessionId=user-001&message='

Invoke-RestMethod -Uri ($base + [uri]::EscapeDataString('我叫小明，我喜欢Java'))
Invoke-RestMethod -Uri ($base + [uri]::EscapeDataString('我刚才说我叫什么'))
```

查看当前记忆：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage2/history?sessionId=user-001'
```

清空记忆：

```powershell
Invoke-RestMethod -Method Delete -Uri 'http://localhost:8080/api/stage2/memory?sessionId=user-001'
```

## 需要读的代码

- `src/main/java/com/example/aistudy/stage2/InMemoryChatMemoryProvider.java`
- `src/main/java/com/example/aistudy/stage2/MemoryAssistant.java`
- `src/main/java/com/example/aistudy/stage2/Stage2Controller.java`

## 核心概念：记忆不等于历史

LangChain4j 官方特别区分：

```text
历史：完整保存用户和 AI 的所有消息
记忆：发送给 LLM 的、可能被裁剪或修改的上下文
```

本阶段使用内存记忆，重启应用后数据丢失。生产环境需要自定义 `ChatMemoryStore` 持久化。

## 代码拆解

### MemoryId

```java
String chat(@MemoryId String sessionId, @UserMessage String userMessage);
```

`@MemoryId` 告诉 AI Service：

1. 这个参数不是提示词内容。
2. 它是用来区分不同用户或会话的 ID。
3. 每个未见过的 ID 会向 `ChatMemoryProvider` 请求一份独立记忆。

### ChatMemoryProvider

```java
@Component("windowChatMemoryProvider")
public class InMemoryChatMemoryProvider implements ChatMemoryProvider {

    private final Map<Object, ChatMemory> memories = new ConcurrentHashMap<>();

    @Override
    public ChatMemory get(Object memoryId) {
        return memories.computeIfAbsent(memoryId, id ->
            MessageWindowChatMemory.builder()
                .id(id)
                .maxMessages(10)
                .build());
    }
}
```

`computeIfAbsent` 保证同一个 `sessionId` 一直拿到同一个 `ChatMemory`。

`MessageWindowChatMemory` 保留最近 N 条消息。窗口满了以后，最旧消息会被淘汰。

### 显式装配

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    chatMemoryProvider = "windowChatMemoryProvider")
```

`chatMemoryProvider` 的值必须与 `@Component` Bean 名称一致。

## 调用时发生了什么

第一次：

```text
UserMessage(我叫小明)
ChatMemory 添加用户消息
调用 LLM
ChatMemory 添加 AiMessage
```

第二次：

```text
ChatMemory.messages()
  = [UserMessage(我叫小明), AiMessage(...), UserMessage(我刚才说我叫什么)]

以上消息 + 当前用户消息一起发送给 LLM
```

## 动手修改

### 必修

把 `maxMessages(10)` 改成 `maxMessages(2)`。

然后连续发送：

```text
我叫小明
我喜欢 Java
我刚才说我叫什么
```

观察模型是否开始遗忘最早的信息。

### 必修

使用两个不同的 `sessionId`：

```text
user-001
user-002
```

验证两个会话互不干扰。

### 可选

实现 `TokenWindowChatMemory`：

```java
return TokenWindowChatMemory.builder()
        .id(id)
        .tokenizer(tokenizer)
        .maxTokens(500)
        .build();
```

对比窗口含义：

```text
MessageWindow：最多保留 N 条消息
TokenWindow：最多保留 N 个 token
```

## 验收标准

- 能解释 `@MemoryId` 的作用。
- 能解释窗口从 10 改成 2 后为什么忘记内容。
- 能区分记忆和历史。
- 知道不同 session 为什么不能共享 `ChatMemory`。

## 提交

```bash
git add .
git commit -m "stage-02: per-session windowed chat memory"
```
