# 13 给 Codex 的逐阶段提示词

这些提示词供你在当前项目继续和 Codex 协作。它们假设你已经运行过对应接口，并希望 Codex 解释代码或指导修改。

## 通用规则

每次让 Codex 解释前，先给出：

1. 当前阶段。
2. 你刚才观察到的输入和输出。
3. 你不理解的代码文件。
4. 明确要求“不要一次生成整套代码”。

## 阶段 0 提示词

```text
请解释当前项目 stage0/Stage0Controller.java 中的 ChatRequest、ChatModel 和 ChatResponse。
我刚调用 /api/stage0/chat 得到回复。请说明：
1. OpenAI starter 是如何自动创建 ChatModel Bean 的？
2. UserMessage 在这里的作用是什么？
3. 让我自己修改哪一行，最容易观察 ChatResponse 的完整结构？
只解释阶段 0，不要引入记忆和工具。
```

## 阶段 1 提示词

```text
请解释 @AiService、@SystemMessage(fromResource=...) 和 @UserMessage 是如何配合工作的。
我想把系统提示词改成文言文风格。请先让我自己尝试，只指出应该修改哪个文件。
然后解释 /api/stage1/template 为什么是低层写法，它比 AI Service 多做了哪些步骤？
```

## 阶段 2 提示词

```text
请解释 stage2 中 @MemoryId、ChatMemoryProvider 和 MessageWindowChatMemory 的关系。
我把窗口改成 2 后，模型忘记了我最早说的名字。请说明消息是如何被淘汰的。
不要直接帮我实现 TokenWindowChatMemory，先告诉我需要准备什么 Tokenizer。
```

## 阶段 3 提示词

```text
请解释 LangChain4j 如何把 WeatherAssistant 方法返回的 WeatherInfo 从模型文本解析成 POJO。
我的 DeepSeek 使用 OpenAI 兼容接口。请说明为什么当前项目没有强制使用 JSON Schema。
如果我新增一个 List<WeatherInfo> 返回方法，框架会怎样处理数组？
```

## 阶段 4 提示词

```text
请按 line-by-line 的方式解释 stage4/RagConfig.java。
重点说明：
1. Document 和 TextSegment 有什么区别？
2. recursive(120, 20) 的两个参数代表什么？
3. EmbeddingStoreContentRetriever 返回的内容最终去了哪里？
然后让我自己尝试把切片大小改成 30，不要提前给我答案。
```

## 阶段 5 提示词

```text
请解释 @Tool 和 @P 如何被转换成模型能理解的 ToolSpecification。
为什么 LLM 不能真正执行 OrderTools.getOrderStatus？完整的工具循环是怎样的？
请指导我新增第二个天气工具，但只给接口和注解骨架，方法实现留给我完成。
```

## 阶段 6 提示词

```text
请解释 stage6 中 TokenStream 如何被 Flux.create 包装成 SSE。
为什么 TokenStream 本身不是 Reactive Streams？
ChatModelListener 的 attributes() 在 onRequest 和 onResponse 之间如何传递数据？
请让我自己实现一个“把请求耗时写入文件”的监听器。
```

## 阶段 7 提示词

```text
请对比 stage7 的工具型 Agent 和 LangChain4j 实验性 @Agent。
当前阶段为什么更适合先学工具型 Agent？
请解释 InputGuardrail.successWith 和 OutputGuardrail.reprompt 分别适合什么场景。
我想新增一个景点工具，请先问我会不会写 @Tool 方法，而不是直接给完整代码。
```

## 阶段 8 提示词

```text
请解释 stage8/CapstoneAssistant 为什么同时配置了 chatMemoryProvider、contentRetriever 和 tools。
请画出一个“先问制度、再问订单、再追问订单”的消息序列。
然后让我自己尝试给综合助手加流式输出，你只负责检查我的修改是否会造成配置冲突。
```

## 进阶提示词

```text
请根据 LangChain4j 官方文档，说明 MCP 和 @Tool 的关系。
要求：
1. 区分 Tools、Resources、Prompts。
2. 给出一个最小 MCP Client 学习路径。
3. 不要求当前项目立刻接入 MCP Server。
4. 如果 API 标记为实验性，请明确说明。
```
