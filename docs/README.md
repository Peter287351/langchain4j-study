# LangChain4j 学习文档

这份文档按“先运行、再拆解、后修改”的顺序设计。不要一次读完，也不要一次生成一个大项目。

## 核心结论

1. 你原来的 17 条笔记方向基本正确，但有几处 API 名称和概念边界需要修正。
2. 你原来的 7 个阶段可以学习，但建议增加阶段 0，并把护轨从 Agent 阶段中稍微独立出来。
3. LangChain4j 当前适合用两条路线同时学习：
   - 低层路线：`ChatModel`、`ChatRequest`、`ChatResponse`、`StreamingChatModel`
   - 高层路线：`@AiService`、`@SystemMessage`、`@UserMessage`、`@MemoryId`、`@Tool`
4. DeepSeek 使用 OpenAI 兼容接口，因此本项目通过 `langchain4j-open-ai-spring-boot-starter` 接入，而不是独立 DeepSeek 模块。

## 学习顺序

```text
阶段 0：跑通最简对话
阶段 1：提示词与 AI Service
阶段 2：多轮记忆
阶段 3：结构化输出
阶段 4：RAG
阶段 5：工具调用
阶段 6：流式输出与可观测性
阶段 7：工具型 Agent 与护轨
阶段 8：综合项目
进阶：多模态、MCP、多 Agent、持久化记忆、评测
```

## 对你原 7 个阶段的评价

你的原方案可以使用，主线没有方向性错误：

```text
最简对话 -> 记忆 -> 结构化输出 -> RAG -> 工具 -> 流式/观测 -> Agent/护轨
```

我做了三处调整：

1. 增加“阶段 0”，把 API Key、Maven、IDEA、Git 和最低层 `ChatModel` 先固定下来。
2. 把“系统提示词和 PromptTemplate”明确放进阶段 1，因为它们虽然简单，却是后面所有阶段的基础。
3. 阶段 7 先学工具型 Agent，再读实验性 `@Agent`；护轨与 Agent 可以一起做，但要理解它们是两个独立机制。

原方案中“DeepSeek 使用 OpenAI 兼容接口”这一点必须保留，本项目没有依赖不存在的独立 `langchain4j-deepseek` 模块。

## 每阶段固定动作

1. 先运行现有接口，确认输出。
2. 找到文档中列出的文件，逐段读代码。
3. 做文档里的“动手修改”。
4. 自己解释：输入发生了什么变化、中间产生了哪些消息、最终输出为什么变化。
5. 用 Git 提交一个小 commit。

## 文档索引

- [00 笔记审查](00-note-review.md)
- [01 学习方法与 Git 流程](01-learning-method.md)
- [02 代码地图](02-project-map.md)
- [03 阶段 0：最简对话](03-stage-00.md)
- [04 阶段 1：提示词与 AI Service](04-stage-01.md)
- [05 阶段 2：对话记忆](05-stage-02.md)
- [06 阶段 3：结构化输出](06-stage-03.md)
- [07 阶段 4：RAG](07-stage-04.md)
- [08 阶段 5：工具调用](08-stage-05.md)
- [09 阶段  7：Agent 与护轨](10-stage-07.md)
- [11 阶段6：流式与可观测性](09-stage-06.md)
- [10 阶段 8：综合项目](11-stage-08.md)
- [12 进阶主题地图](12-advanced-topics.md)
- [13 给 Codex 的逐阶段提示词](13-codex-prompts.md)
