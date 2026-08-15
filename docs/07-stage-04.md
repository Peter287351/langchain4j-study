# 07 阶段 4：RAG

## 目标

实现一个公司制度问答机器人：

```text
文本知识库 -> 切片 -> 本地向量化 -> 内存向量存储
用户问题 -> 向量检索 -> 拼接资料 -> LLM 回答
```

## 运行

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage4/ask?question=员工一年有几天年假'
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage4/ask?question=出差住宿报销标准是什么'
```

查看实际检索到哪些片段：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage4/sources?question=病假需要什么材料'
```

问知识库外的问题：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage4/ask?question=公司附近有什么好吃的餐厅'
```

预期回答会说明知识库中没有相关内容，而不是编造。

## 需要读的代码

- `src/main/java/com/example/aistudy/stage4/RagConfig.java`
- `src/main/java/com/example/aistudy/stage4/RagAssistant.java`
- `src/main/java/com/example/aistudy/stage4/Stage4Controller.java`
- `src/main/resources/knowledge/company-policy.txt`

## 代码拆解

### 本地嵌入模型

```java
@Bean
public EmbeddingModel localEmbeddingModel() {
    return new BgeSmallZhV15EmbeddingModel();
}
```

这个模型运行在本 Java 进程内，适合学习，不依赖额外 API Key。

它的输入是文本，输出是 512 维向量。

### 加载文档

```java
String text = new ClassPathResource("knowledge/company-policy.txt")
        .getContentAsString(StandardCharsets.UTF_8);

Document document = Document.from(
        text,
        Metadata.from("source", "company-policy.txt"));
```

`Document` 是“完整知识文件”的抽象。

`Metadata` 可以记录来源、作者、更新时间等信息。

### 切片

```java
DocumentSplitter splitter = DocumentSplitters.recursive(120, 20);
List<TextSegment> segments = splitter.split(document);
```

参数含义：

```text
120：目标片段最大字符数
20：相邻片段最大重叠字符数
```

切片比发送整个文档更省 token，也让检索结果更聚焦。

### 向量化与存储

```java
Response<List<Embedding>> response =
        localEmbeddingModel.embedAll(segments);

InMemoryEmbeddingStore<TextSegment> store =
        new InMemoryEmbeddingStore<>();

store.addAll(response.content(), segments);
```

`embedAll` 把每个文本片段转换成向量。

`addAll` 把向量和原始文本一起保存，这样检索到向量后还能拿到可读文本。

### 检索器

```java
new EmbeddingStoreContentRetriever(
        companyPolicyEmbeddingStore,
        localEmbeddingModel,
        3);
```

每次用户提问：

1. 问题被嵌入为向量。
2. 在向量存储中找最相似的向量。
3. 最多返回 3 个相关文本片段。

### AI Service 装配 ContentRetriever

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    contentRetriever = "companyPolicyContentRetriever")
public interface RagAssistant {
    String ask(@UserMessage String question);
}
```

这里没有手动拼接检索结果。AI Service 自动执行：

```text
retrieve -> augment -> generate
```

### 系统提示词

```java
@SystemMessage("""
        你是公司制度问答助手。
        1. 只能根据提供的检索资料回答...
        2. 如果资料不足...
        """)
```

RAG 不保证模型一定遵守“只根据资料回答”，因此系统提示词仍然很重要。

## RAG 的三个阶段

### Ingestion

```text
加载 -> 清洗 -> 切片 -> 嵌入 -> 存储
```

### Retrieval

```text
问题向量化 -> 语义搜索 -> 可选重排 -> 返回相关片段
```

### Generation

```text
相关片段 + 原始问题 -> LLM 回答
```

## 动手修改

### 必修

把切片大小改成：

```java
DocumentSplitters.recursive(30, 10)
```

调用 `/sources`，观察片段变得更碎。问同一问题，比较回答质量。

### 必修

在知识库中增加一段无关的餐厅推荐文本，再问年假问题，观察检索是否仍能命中正确片段。

### 可选

增加第二个文本文件，用 `DocumentSplitters.recursive(...).splitAll(...)` 加载多个文档，并为每个文档设置不同 `source` 元数据。

### 可选

把 `maxResults` 从 3 改成 1，比较答案是否因为上下文不足而变差。

## 验收标准

- 能画出 RAG 的 Ingestion 和 Query 两条链路。
- 能说明嵌入模型和聊天模型不同。
- 能解释切片大小、重叠、检索条数如何影响答案。
- 知道内存向量存储不适合生产环境。

## 提交

```bash
git add .
git commit -m "stage-04: RAG with local embedding and in-memory store"
```
