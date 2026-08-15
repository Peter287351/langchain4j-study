# 11 阶段 8：综合项目

## 目标

把前面的能力组合成一个企业助手：

```text
多轮记忆
  +
RAG 制度检索
  +
订单工具调用
```

## 运行

```powershell
$base = 'http://localhost:8080/api/stage8/chat?sessionId=employee-001&message='

Invoke-RestMethod -Uri ($base + [uri]::EscapeDataString('员工一年有几天年假'))
Invoke-RestMethod -Uri ($base + [uri]::EscapeDataString('订单23456现在怎么样'))
Invoke-RestMethod -Uri ($base + [uri]::EscapeDataString('再说一遍刚才的订单状态'))
```

最后一次请求可以验证：

1. 会话记住了前面的订单号。
2. AI 可以结合工具结果回答。
3. 同一 session 的上下文仍然有效。

## 需要读的代码

- `src/main/java/com/example/aistudy/stage8/CapstoneAssistant.java`
- `src/main/java/com/example/aistudy/stage8/Stage8Controller.java`

## 代码拆解

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    chatMemoryProvider = "windowChatMemoryProvider",
    contentRetriever = "companyPolicyContentRetriever",
    tools = "orderTools")
public interface CapstoneAssistant {

    @SystemMessage("""
            你是企业内部综合助手。
            1. 涉及公司制度时，优先依据检索资料回答。
            2. 用户询问订单状态且给出了订单号时，调用订单工具。
            3. 缺少关键参数时先询问，不要猜测。
            4. 记住当前会话已经提供过的信息，避免重复提问。
            """)
    String chat(
            @MemoryId String sessionId,
            @UserMessage String userMessage);
}
```

显式装配一次指定了：

```text
chatModel
chatMemoryProvider
contentRetriever
tools
```

这就是 LangChain4j AI Service 的组装价值：接口不变，组件可以按业务需要组合。

## 综合请求流

### 问制度

```text
MemoryId = employee-001
  -> RAG 检索公司制度
  -> 检索结果加入上下文
  -> LLM 回答
  -> 回答写入记忆
```

### 问订单

```text
MemoryId = employee-001
  -> 从记忆中带出历史
  -> LLM 判断需要 orderTools
  -> 执行工具
  -> 工具结果回传
  -> LLM 生成最终回答
```

### 再次询问

```text
新 UserMessage
  + 历史 UserMessage/AiMessage
  + 历史 ToolExecutionRequest/ToolExecutionResultMessage
  -> LLM 综合上下文回答
```

## 为什么这个阶段很重要

真实业务系统很少只使用一个 LangChain4j 能力。综合项目帮助你理解：

- 组件之间如何组合。
- 记忆和 RAG 的上下文是否冲突。
- 工具循环中记忆如何处理。
- 系统提示词如何协调多个能力。

## 动手修改

### 必修

给综合助手增加输出护轨：

```java
@OutputGuardrails(HotelTermOutputGuardrail.class)
```

观察输出改写是否仍然生效。

### 必修

新增一个“查工资条”工具，并在系统提示词中规定只有特定角色可以调用。尝试让用户绕过限制，观察提示注入风险。

### 可选

把阶段 6 的流式模型接入综合助手，返回 `TokenStream`，并把 `/api/stage8/stream` 改成 SSE。

### 可选

给综合助手增加 `@V("city")` 等模板变量，体验模板和工具参数如何协同。

## 验收标准

- 能解释为什么一个接口需要同时配置模型、记忆、检索器和工具。
- 能追踪一个综合请求的消息序列。
- 能识别记忆窗口与 RAG 上下文是不同来源。

## 提交

```bash
git add .
git commit -m "stage-08: integrated assistant with memory, RAG and tools"
```
