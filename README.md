# LangChain4j 实战学习项目

这是一个面向 Java 后端的 LangChain4j 学习项目，代码使用：

- Java 21
- Spring Boot 3.5.16
- Maven
- LangChain4j 1.19.0
- DeepSeek `deepseek-v4-flash` API

项目不是只讲理论，而是把每个知识点拆成可以运行的 REST 接口，按阶段推进：

| 阶段 | 主题 | 接口前缀 |
|---|---|---|
| 0 | 最简对话与低层 `ChatModel` | `/api/stage0` |
| 1 | 系统提示词、提示词模板、`@AiService` | `/api/stage1` |
| 2 | 多轮记忆、会话隔离、滑动窗口 | `/api/stage2` |
| 3 | 结构化输出与 POJO 解析 | `/api/stage3` |
| 4 | RAG、文档切片、向量检索 | `/api/stage4` |
| 5 | `@Tool` 工具调用 | `/api/stage5` |
| 6 | TokenStream、SSE、监听与可观测性 | `/api/stage6` |
| 7 | 工具型 Agent、输入/输出护轨 | `/api/stage7` |
| 8 | 综合项目：记忆 + RAG + 工具 | `/api/stage8` |

完整学习文档从 [docs/README.md](docs/README.md) 开始。

## 快速运行

### 1. 配置 DeepSeek

项目不会把 API Key 写进源码。推荐在 IDEA 的 Spring Boot Run Configuration 中设置环境变量：

```text
DEEPSEEK_API_KEY=你的 API Key
DEEPSEEK_MODEL=deepseek-v4-flash
DEEPSEEK_BASE_URL=https://api.deepseek.com/v1
```

默认值已经写在 `src/main/resources/application.yml` 中，只有 `DEEPSEEK_API_KEY` 必须替换。

> 安全提示：不要把真实 Key 提交到 GitHub。这个项目的 `.gitignore` 已经忽略 `.env`、`application-local.yml`、`secrets/` 和 `credentials/`。

### 2. 用 IDEA 打开

使用 IDEA 2024 打开当前目录，等待 Maven 依赖同步完成，然后运行主类：

```text
com.example.aistudy.LangChain4jDeepseekCourseApplication
```

也可以在终端执行：

```powershell
mvn spring-boot:run
```

首次运行会下载约 90 MB 的本地中文嵌入模型运行库，这是阶段 4 RAG 使用的本地向量模型。

### 3. 测试接口

最简对话：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage0/chat?message=你好'
```

多轮记忆：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage2/chat?sessionId=user-001&message=我叫小明'
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage2/chat?sessionId=user-001&message=我叫什么'
```

工具调用：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage5/chat?message=订单12345状态如何'
```

RAG：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage4/ask?question=员工一年有几天年假'
```

## 建议的 Git 学习节奏

建议每完成一个阶段提交一次，不要等到最后一次性提交：

```bash
git init
git add .
git commit -m "stage-00: run minimal chat"

git checkout -b stage-01-prompt
# 修改代码并完成练习
git add .
git commit -m "stage-01: external system prompt and template"
```

详细命令、Codex 协作方式和每个阶段的学习要求见：

- [00 笔记审查](docs/00-note-review.md)
- [01 学习方法与 Git 流程](docs/01-learning-method.md)
- [02 代码地图](docs/02-project-map.md)
- [03 阶段 0：最简对话](docs/03-stage-00.md)
- [04 阶段 1：提示词与 AI Service](docs/04-stage-01.md)
- [05 阶段 2：对话记忆](docs/05-stage-02.md)
- [06 阶段 3：结构化输出](docs/06-stage-03.md)
- [07 阶段 4：RAG](docs/07-stage-04.md)
- [08 阶段 5：工具调用](docs/08-stage-05.md)
- [09 阶段 6：流式与可观测性](docs/09-stage-06.md)
- [10 阶段 7：Agent 与护轨](docs/10-stage-07.md)
- [11 阶段 8：综合项目](docs/11-stage-08.md)
- [12 进阶主题地图](docs/12-advanced-topics.md)
- [13 给 Codex 的逐阶段提示词](docs/13-codex-prompts.md)
