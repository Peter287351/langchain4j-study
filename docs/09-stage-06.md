# 09 阶段 6：流式输出与可观测性

## 目标

1. 使用 `TokenStream` 逐 token 返回内容。
2. 使用 `Flux<String>` 输出 SSE。
3. 通过 `ChatModelListener` 记录耗时和 token 使用量。

## 运行

浏览器访问：

```text
http://localhost:8080/api/stage6/stream?message=用30个字介绍流式输出
```

或使用 PowerShell：

```powershell
Invoke-WebRequest -Uri 'http://localhost:8080/api/stage6/stream?message=你好'
```

观察响应是多个 `data:` 事件，而不是一次性返回完整文本。

低层写法：

```text
http://localhost:8080/api/stage6/stream-low-level?message=你好
```

## 需要读的代码

- `src/main/java/com/example/aistudy/stage6/StreamingAssistant.java`
- `src/main/java/com/example/aistudy/stage6/Stage6Controller.java`
- `src/main/java/com/example/aistudy/stage6/TimingTokenUsageListener.java`

## 代码拆解

### 高层 TokenStream

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    streamingChatModel = "openAiStreamingChatModel")
public interface StreamingAssistant {

    TokenStream stream(@UserMessage String userMessage);
}
```

注意这里使用 `streamingChatModel`，不是 `chatModel`。

AI Service 方法返回 `TokenStream`，表示不会等完整结果。

### 注册回调

```java
TokenStream tokenStream = assistant.stream(message);

tokenStream.onPartialResponse(emitter::next)
        .onCompleteResponse(response -> emitter.complete())
        .onError(emitter::error)
        .start();
```

回调含义：

```text
onPartialResponse：每次收到一个或多个 token
onCompleteResponse：完整响应结束
onError：流式调用失败
start：真正开始请求
```

`TokenStream` 本身不是 `Publisher`，因此用 `Flux.create()` 将其包装为 SSE。

### 低层 StreamingChatModel

```java
streamingChatModel.chat(message, new StreamingChatResponseHandler() {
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
});
```

对比高层 AI Service，低层写法更接近模型，但需要自己处理消息构造。

## ChatModelListener

```java
@Component
public class TimingTokenUsageListener implements ChatModelListener {

    @Override
    public void onRequest(ChatModelRequestContext requestContext) {
        requestContext.attributes().put("startNanos", System.nanoTime());
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
        // 计算耗时、读取 token usage
    }

    @Override
    public void onError(ChatModelErrorContext errorContext) {
        // 记录错误
    }
}
```

OpenAI starter 的 AutoConfig 会收集所有 `ChatModelListener` Bean，并在创建 ChatModel 时注册。

`attributes()` 可以在 request 和 response 之间传递数据，用来计算耗时。

## 两层可观测性

```text
ChatModelListener：
  适合观察单次底层模型请求

AI Service Events：
  适合观察一次 AI Service 调用中的多轮 LLM、工具和护栏事件
```

本项目阶段 6 学习 `ChatModelListener`，AI Service 事件属于进阶内容。

## 动手修改

### 必修

把 `/stream` 接口的 `onPartialResponse` 改为：

```java
emitter.next("[" + partialResponse + "]");
```

观察返回结果中每个 token 的边界。

### 必修

在 `TimingTokenUsageListener` 中打印模型名称和消息数量，观察一次工具调用可能发生几轮模型请求。

### 可选

把日志从控制台改成写入文件，例如使用 `Files.writeString` 追加到 `logs/call-metrics.log`。

注意不要把日志文件提交到 Git。

### 可选

比较 `/stream` 和 `/stream-low-level` 的响应，说明高层 AI Service 省略了什么。

## 验收标准

- 能说明 `TokenStream` 为什么不是 Reactive Streams。
- 能实现 SSE 接口。
- 能解释 `StreamingChatModel` 和 `ChatModel` 的区别。
- 能通过 listener 记录耗时和 token 数。

## 提交

```bash
git add .
git commit -m "stage-06: SSE streaming and chat model observability"
```
