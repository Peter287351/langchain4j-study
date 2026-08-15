# 00 笔记审查

结论：你的 17 条笔记作为概念地图是合格的，但有几处需要升级，否则在学习 1.19 官方 API 时会被旧名称误导。

## 逐条审查

### 1. ChatModel

你的理解基本正确。

需要补充：

- 当前 LangChain4j 1.19 的高层对话接口是 `dev.langchain4j.model.chat.ChatModel`。
- 早期教程常写的 `ChatLanguageModel` 已经过时，不应继续作为主入口。
- `ChatModel` 不是负责“生成整段文本的唯一接口”，它只是聊天模型入口；真正发送的是 `ChatRequest`，结果封装在 `ChatResponse`。
- `StreamingChatModel` 是流式版本，不应和 `ChatModel` 混为一谈。

修正版：

> `ChatModel` 是聊天模型的统一接口，接收 `ChatRequest` 并返回 `ChatResponse`。它属于低层 API；上层可以使用 `@AiService` 进一步简化调用。

### 2. 多模态

方向正确，但“通过不同类型的 Message”不够准确。

更准确的说法：

> 消息类型表达的是角色：`SystemMessage`、`UserMessage`、`AiMessage`、`ToolExecutionResultMessage`。内容类型表达的是媒体：`TextContent`、`ImageContent` 等。一个 `UserMessage` 可以同时包含文本和图片内容。

还要注意：多模态取决于具体模型和提供商，不是所有模型都支持图片。

### 3. 系统提示词

正确。

建议补充：

- `@SystemMessage(fromResource = "...")` 可以从 classpath 读取外部提示词文件。
- 提示词不是单纯字符串，可以使用 `{{变量名}}` 模板变量。
- `SystemMessage` 在记忆中会被特殊处理，只保留最新一份；这是官方实现细节，对学习记忆有帮助。

### 4. AI Service

你的描述抓住了重点。

建议修正一个措辞：

> 它不是单纯的“通过反射生成实现”，而是定义接口后由框架生成代理实现，再根据方法参数和返回类型装配模型、提示词、记忆、检索器和工具。

常见返回类型包括：

- `String`
- `ChatResponse`
- `TokenStream`
- 自定义 POJO
- `List<POJO>`

### 5. 对话记忆

基本正确，但必须区分两个概念：

- 历史：用户和 AI 的完整消息记录，通常是 UI 中展示的内容。
- 记忆：发送给 LLM 的、经过裁剪或整理的上下文。

LangChain4j 的 `ChatMemory` 管理的是“记忆”，不一定等于完整历史。

另外，记忆不会无条件自动发生。使用 `@MemoryId` 时，必须给 AI Service 配置 `ChatMemoryProvider`。

### 6. 结构化输出

你的三种方式划分是对的，但 1.19 的术语略有变化。

当前可表示为：

1. Prompt 模式：提示词要求 JSON，应用自己解析。
2. JSON Schema 模式：请求参数中带 `ResponseFormat` 和 `JsonSchema`，模型输出受 Schema 约束。
3. AI Service 模式：接口方法直接返回 POJO，框架根据模型能力决定是否生成 Schema，并负责解析。

重要限制：

- DeepSeek 通过 OpenAI 兼容接口接入时，不要默认它支持任意 JSON Schema。
- 本项目阶段 3 使用的是“AI Service 自动解析 + 强提示词”的可靠组合。

### 7. RAG

正确。

建议补上一句完整流水线：

```text
Ingestion：加载 -> 清洗 -> 切片 -> 嵌入 -> 存储
Retrieval：问题向量化 -> 语义搜索 -> 可选重排
Generation：检索内容 + 用户问题 -> LLM 回答
```

### 8. 文档加载与切片

正确。

需要补充：

- 切片大小不是只看字数，还要考虑 token 数。
- 切片重叠可以减少信息被切断的风险。
- 嵌入模型和聊天模型是两个不同的模型。

### 9. 工具调用

正确。

需要强调：

- LLM 本身不会执行 Java 方法。
- LLM 只生成 `ToolExecutionRequest`，AI Service 才负责真正执行方法，并把结果作为 `ToolExecutionResultMessage` 回传给 LLM。

### 10. MCP

基本正确，但 MCP 不只是“工具协议”。

当前 MCP 还涉及：

- Tools
- Resources
- Prompts

它解决的是“AI 应用与外部能力之间的标准连接方式”，不是简单替代 `@Tool`。`@Tool` 适用于本地 Java 方法，MCP 更适合跨进程、跨语言、可发现的工具。

### 11. 护轨

你的理解方向对，但“类似拦截器”只对了一半。

LangChain4j 1.19 提供正式抽象：

- `InputGuardrail`
- `OutputGuardrail`
- `InputGuardrailResult`
- `OutputGuardrailResult`

输入护轨可以阻止请求；输出护轨可以拒绝、改写、重试或重新提示。它们只适用于 AI Service 高层 API。

### 12. 可观测性

概念正确。

当前存在两层：

- `ChatModelListener`：低层 ChatModel 请求、响应、错误。
- AI Service 事件：`AiServiceStartedEvent`、`AiServiceCompletedEvent`、`ToolExecutedEvent` 等。

你笔记里的 `ChatModelListener` 名称在 1.19 仍然正确，但应该说明它和 AI Service 可观测性不是一回事。

### 13. 流式输出

需要修正：

- 低层 API 使用 `StreamingChatModel` 和 `StreamingChatResponseHandler`。
- 高层 AI Service 可以返回 `TokenStream`。
- `TokenStream` 本身不是 Reactive Streams，本项目通过 `Flux.create()` 适配为 SSE。

### 14. Agent

你的直觉是对的，但要注意版本边界。

- 传统“工具型 Agent”：AI Service + `@Tool` + 多轮工具循环。
- 1.19 的 `@Agent` 属于实验性 `langchain4j-agentic` 模块，更适合学习工作流编排，不应把它当成唯一 Agent 写法。

本项目阶段 7 先实现“工具型 Agent”，这比直接学实验性多 Agent API 更有基础价值。

### 15. 链与工作流

这条需要调整：

LangChain4j 不像 LangChain Python 那样以“通用 Chain DSL”为核心。它更强调：

- RAG 流水线
- AI Service 自动装配
- `langchain4j-agentic` 中的 Sequence、Loop、Parallel 等工作流

建议把“链”理解为业务流程，而不是必须寻找一个叫 `Chain` 的类。

### 16. 嵌入模型与向量存储

正确。

本项目为了学习方便，使用进程内中文模型 `bge-small-zh-v1.5` 和 `InMemoryEmbeddingStore`。生产环境通常会换成更稳定的服务化嵌入模型和持久化向量数据库。

### 17. 框架生态集成

正确。

需要补充 Spring Boot 的命名规律：

```text
langchain4j-{integration}-spring-boot-starter
```

本项目的两个关键依赖：

```text
langchain4j-spring-boot-starter
langchain4j-open-ai-spring-boot-starter
```

## 需要立即改掉的旧词汇

| 旧词汇 | 当前建议 |
|---|---|
| `ChatLanguageModel.generate()` | `ChatModel.chat()` |
| `ChatLanguageModel` | `ChatModel` |
| `MessageWindowChatMemory` 是唯一记忆 | 还有 `TokenWindowChatMemory` |
| 只有 `@Tool` 才能做外部调用 | MCP、ToolProvider 也可 |
| 流式主要靠 Reactive Streams | 高层主要是 `TokenStream` |
| `@Agent` 是唯一 Agent API | 它是实验性 Agentic 模块的一部分 |
