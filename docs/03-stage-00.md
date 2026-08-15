# 03 阶段 0：最简对话

## 目标

理解一个最小 LangChain4j 调用的完整链路：

```text
HTTP 请求 -> Controller -> ChatModel -> DeepSeek API -> 文本回复
```

不要在这个阶段加入记忆、工具或 RAG。

## 运行

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage0/chat?message=你好'
```

换一个问题：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage0/chat?message=用一句话解释什么是依赖注入'
```

## 需要读的代码

- `src/main/java/com/example/aistudy/stage0/Stage0Controller.java`
- `src/main/resources/application.yml`
- `pom.xml`

## 代码拆解

### Controller

```java
@RestController
@RequestMapping("/api/stage0")
public class Stage0Controller {

    private final ChatModel chatModel;

    public Stage0Controller(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
}
```

这里没有手动创建 `ChatModel`。因为引入了 OpenAI Spring Boot starter，并且配置了 `api-key`，Spring 自动创建了一个名为 `openAiChatModel` 的 Bean。

注入类型是统一接口 `ChatModel`，不是具体类 `OpenAiChatModel`。这就是 LangChain4j 想提供的“提供商无关抽象”。

### 构造请求

```java
ChatRequest request = ChatRequest.builder()
        .messages(UserMessage.from(message))
        .build();
```

`UserMessage.from(message)` 创建一个角色为用户、内容为文本的消息。

`ChatRequest` 会包含：

- 消息列表
- 模型参数
- 可选工具
- 可选响应格式

阶段 0 只放了一条用户消息。

### 调用模型

```java
ChatResponse response = chatModel.chat(request);
return response.aiMessage().text();
```

`ChatResponse` 不只包含文本，还包含：

- `AiMessage`
- 元数据
- token 使用量
- 完成原因

`aiMessage().text()` 只取出最终文本。

## 关键 API

```text
ChatModel
ChatRequest
ChatResponse
UserMessage
AiMessage
```

特别注意：

```text
不要使用旧教程中的 ChatLanguageModel.generate()
当前接口是 ChatModel.chat()
```

## 动手修改

### 必修

把 `application.yml` 中的 `temperature` 改为：

```yaml
temperature: 1.2
```

观察回答的随机性。

然后改回 `0.2`，观察回答是否更稳定。

### 必修

把 Controller 的返回改为：

```java
return response.toString();
```

重新运行，观察 `ChatResponse` 里除了文本还有什么。

改回原实现后再提交。

### 可选

在 Controller 中打印 token 使用量：

```java
response.metadata().tokenUsage();
```

理解为什么 `metadata()` 或 `tokenUsage()` 可能需要判空。

## 验收标准

- 能通过 IDEA 启动项目。
- 能通过接口拿到 DeepSeek 的非空回复。
- 能说出 `ChatRequest` 和 `ChatResponse` 的作用。
- 知道 `ChatModel` 是接口，`OpenAiChatModel` 是当前实现。

## 提交

```bash
git add .
git commit -m "stage-00: minimal chat through ChatModel"
```
