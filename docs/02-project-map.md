# 02 代码地图

## 项目结构

```text
langchain4j-deepseek-course/
├─ pom.xml
├─ README.md
├─ docs/
│  ├─ README.md
│  ├─ 00-note-review.md
│  ├─ 01-learning-method.md
│  ├─ 02-project-map.md
│  └─ 03-stage-00.md ... 12-advanced-topics.md
└─ src/main/
   ├─ java/com/example/aistudy/
   │  ├─ LangChain4jDeepseekCourseApplication.java
   │  ├─ common/ApiExceptionHandler.java
   │  ├─ stage0/Stage0Controller.java
   │  ├─ stage1/PromptAssistant.java
   │  ├─ stage1/Stage1Controller.java
   │  ├─ stage2/InMemoryChatMemoryProvider.java
   │  ├─ stage2/MemoryAssistant.java
   │  ├─ stage2/Stage2Controller.java
   │  ├─ stage3/WeatherInfo.java
   │  ├─ stage3/WeatherAssistant.java
   │  ├─ stage3/Stage3Controller.java
   │  ├─ stage4/RagConfig.java
   │  ├─ stage4/RagAssistant.java
   │  ├─ stage4/Stage4Controller.java
   │  ├─ stage5/OrderTools.java
   │  ├─ stage5/OrderAssistant.java
   │  ├─ stage5/Stage5Controller.java
   │  ├─ stage6/TimingTokenUsageListener.java
   │  ├─ stage6/StreamingAssistant.java
   │  ├─ stage6/Stage6Controller.java
   │  ├─ stage7/TravelTools.java
   │  ├─ stage7/ProfanityInputGuardrail.java
   │  ├─ stage7/HotelTermOutputGuardrail.java
   │  ├─ stage7/TravelAssistant.java
   │  ├─ stage7/Stage7Controller.java
   │  ├─ stage8/CapstoneAssistant.java
   │  └─ stage8/Stage8Controller.java
   └─ resources/
      ├─ application.yml
      ├─ prompts/
      │  ├─ stage1-system-message.txt
      │  └─ stage1-user-template.txt
      └─ knowledge/company-policy.txt
```

## 依赖关系

```text
Spring Boot 3.5.16
  └─ spring-boot-starter-web
  └─ spring-boot-starter-webflux
  └─ langchain4j-spring-boot-starter
       └─ langchain4j 1.19.0
  └─ langchain4j-open-ai-spring-boot-starter
       └─ langchain4j-open-ai 1.19.0
  └─ langchain4j-embeddings-bge-small-zh-v15
```

为什么使用 OpenAI starter 连接 DeepSeek？

DeepSeek 提供 OpenAI 兼容的 `/v1/chat/completions` 接口。LangChain4j 的 `OpenAiChatModel` 支持自定义 `baseUrl`，因此可以复用已经成熟的 HTTP 客户端、重试和参数处理。

## 配置文件

核心配置在：

```text
src/main/resources/application.yml
```

关键项：

```yaml
langchain4j:
  open-ai:
    chat-model:
      base-url: ${DEEPSEEK_BASE_URL:https://api.deepseek.com/v1}
      api-key: ${DEEPSEEK_API_KEY:replace-with-your-deepseek-api-key}
      model-name: ${DEEPSEEK_MODEL:deepseek-v4-flash}
      max-completion-tokens: 2048
```

注意 `max-completion-tokens`：`deepseek-v4-flash` 会产生推理 token，只设置很短的最大 token 数可能导致最终回复为空。

## 接口总览

| 方法 | 地址 | 参数 |
|---|---|---|
| GET | `/api/stage0/chat` | `message` |
| GET | `/api/stage1/chat` | `message` |
| GET | `/api/stage1/template` | `topic`, `goal` |
| GET | `/api/stage2/chat` | `sessionId`, `message` |
| GET | `/api/stage2/history` | `sessionId` |
| DELETE | `/api/stage2/memory` | `sessionId` |
| GET | `/api/stage3/weather` | `city` |
| GET | `/api/stage3/weather-list` | `cities` |
| GET | `/api/stage4/ask` | `question` |
| GET | `/api/stage4/sources` | `question` |
| GET | `/api/stage5/chat` | `message` |
| GET | `/api/stage6/stream` | `message` |
| GET | `/api/stage6/stream-low-level` | `message` |
| GET | `/api/stage7/plan` | `message` |
| GET | `/api/stage8/chat` | `sessionId`, `message` |

## Bean 与 AI Service 装配

Spring Boot starter 会扫描所有标注 `@AiService` 的接口。

本项目为了避免不同阶段互相污染，大部分 AI Service 使用显式装配：

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    chatMemoryProvider = "windowChatMemoryProvider")
```

显式装配可以指定：

- `chatModel`
- `streamingChatModel`
- `chatMemory`
- `chatMemoryProvider`
- `contentRetriever`
- `retrievalAugmentor`
- `toolProvider`
- `tools`

## 常见请求流

最简对话：

```text
HTTP Controller
  -> ChatModel.chat(ChatRequest)
  -> DeepSeek /v1/chat/completions
  -> ChatResponse.aiMessage().text()
  -> HTTP String
```

AI Service：

```text
HTTP Controller
  -> Spring 代理的 Assistant 接口
  -> 组装 SystemMessage + UserMessage
  -> ChatModel.chat()
  -> 解析返回类型
  -> HTTP 响应
```

带工具：

```text
用户消息
  -> LLM 返回 ToolExecutionRequest
  -> LangChain4j 执行 OrderTools.getOrderStatus()
  -> ToolExecutionResultMessage 回传 LLM
  -> LLM 生成自然语言回答
```

RAG：

```text
用户问题
  -> ContentRetriever.retrieve(Query)
  -> 向量搜索
  -> 检索到的 TextSegment
  -> 与用户问题一起发给 LLM
```
