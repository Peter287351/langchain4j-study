# 12 进阶主题地图

完成阶段 0 到 8 后，再按下面顺序扩展。以下主题不要求一次全部实现。

## 1. 多模态

核心类：

```text
TextContent
ImageContent
UserMessage.from(Content...)
```

示例思路：

```java
UserMessage message = UserMessage.from(
        TextContent.from("请描述这张图片"),
        ImageContent.from(imageUrl, ImageContent.DetailLevel.LOW));
```

注意：

- 图片支持取决于模型。
- 图片 URL、Base64 和本地文件方式需要按提供商文档确认。
- 不要假设所有聊天模型都支持图片输入。

## 2. 文档加载与解析

常用文档加载器：

```text
FileSystemDocumentLoader
ClassPathDocumentLoader
UrlDocumentLoader
```

常用解析器：

```text
TextDocumentParser
ApachePdfBoxDocumentParser
ApachePoiDocumentParser
ApacheTikaDocumentParser
MarkdownDocumentParser
```

生产环境处理 PDF 和 Word 时，先关注：

```text
文本抽取质量
表格和目录丢失
页码与元数据保留
编码和换行
```

## 3. 嵌入存储

本课程使用：

```text
InMemoryEmbeddingStore
```

生产环境可选：

```text
Milvus
Redis
Chroma
Elasticsearch
PgVector
```

选择向量数据库时考虑：

- 是否已有运维体系
- 是否支持过滤
- 是否支持持久化
- 数据规模
- 写入和查询延迟

## 4. 持久化记忆

实现 `ChatMemoryStore`：

```java
public class DatabaseChatMemoryStore implements ChatMemoryStore {

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        // 从数据库读取
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        // 更新数据库
    }

    @Override
    public void deleteMessages(Object memoryId) {
        // 删除会话
    }
}
```

需要注意：

- 消息淘汰也会触发 `updateMessages`
- 工具消息和普通消息要一起保存
- 多实例部署时需要可共享存储

## 5. TokenWindowChatMemory

相比消息窗口，Token 窗口更接近模型上下文限制。

需要：

```text
Tokenizer
maxTokens
```

适合消息长度差异较大的场景。

## 6. 高级 RAG

可以进一步学习：

```text
QueryTransformer
QueryRouter
ContentAggregator
ReRanker
MetadataFilter
```

典型流程：

```text
用户问题
  -> 查询转换
  -> 路由
  -> 多路检索
  -> 重排
  -> 聚合
  -> LLM 回答
```

## 7. JSON Schema 低层 API

适合模型确实支持 JSON Schema 时：

```java
ResponseFormat responseFormat = ResponseFormat.builder()
        .type(ResponseFormatType.JSON)
        .jsonSchema(JsonSchema.builder()
                .name("Person")
                .rootElement(JsonObjectSchema.builder()
                        .addStringProperty("name")
                        .addIntegerProperty("age")
                        .required("name", "age")
                        .build())
                .build())
        .build();
```

对于 DeepSeek 兼容接口，先查看具体模型能力，不要盲目开启。

## 8. 模型参数

常用参数：

```text
temperature
topP
maxCompletionTokens
stopSequences
frequencyPenalty
presencePenalty
```

建议学习时一次只改一个参数，并记录：

- 输入
- 输出
- 是否变稳定
- 是否出现重复
- 延迟和 token 数

## 9. MCP

LangChain4j 提供：

```text
langchain4j-mcp
langchain4j-mcp-docker
```

高层工具接入可以使用 `McpToolProvider`。

理解 MCP 时不要只看“工具”，还要关注：

```text
Tools
Resources
Prompts
Client/Server
Transport
```

## 10. 多 Agent 与工作流

实验性模块：

```text
langchain4j-agentic
```

模式：

```text
Sequence
Loop
Parallel
```

学习建议：

1. 先能清楚描述单个工具型 Agent。
2. 再学习多个 Agent 如何共享状态。
3. 最后再使用实验性编排 API。

## 11. 测试与评估

不要只靠肉眼判断输出。

可以设计：

```text
黄金问答集
输出 Schema 校验
工具参数断言
护轨单元测试
延迟和 token 指标
```

LangChain4j 提供 `langchain4j-test` 等测试工具。

## 12. 错误处理与限流

生产系统需要：

```text
超时
重试
限流
降级
缓存
敏感信息脱敏
日志分级
```

本项目已经展示：

- `ApiExceptionHandler`
- `ChatModelListener`
- 护轨

下一步可以添加模型请求日志脱敏，确保 API Key、用户手机号等不被记录。

## 13. 生产环境建议

```text
API Key 使用环境变量或密钥管理服务
提示词做版本管理
聊天记忆持久化
向量库持久化
模型调用做监控和告警
对用户输入做审计
避免把完整模型响应直接作为系统决策依据
```
