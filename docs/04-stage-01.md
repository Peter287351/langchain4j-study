# 04 阶段 1：提示词与 AI Service

## 目标

理解：

1. 系统提示词如何设定角色。
2. 提示词模板如何分离文本和变量。
3. `@AiService` 如何用接口代替大量低层代码。

## 运行

高层 AI Service：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage1/chat?message=用三句话解释什么是RAG'
```

低层模板：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage1/template?topic=接口&goal=理解概念'
```

## 需要读的代码

- `src/main/java/com/example/aistudy/stage1/PromptAssistant.java`
- `src/main/java/com/example/aistudy/stage1/Stage1Controller.java`
- `src/main/resources/prompts/stage1-system-message.txt`
- `src/main/resources/prompts/stage1-user-template.txt`

## 代码拆解

### AI Service 接口

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel")
public interface PromptAssistant {

    @SystemMessage(fromResource = "/prompts/stage1-system-message.txt")
    String chat(@UserMessage String userMessage);
}
```

这个接口本身没有实现类。

Spring starter 扫描到 `@AiService` 后，会创建代理 Bean。调用 `assistant.chat(...)` 时，代理会：

1. 读取系统提示词资源。
2. 创建 `SystemMessage`。
3. 用 `@UserMessage` 参数创建 `UserMessage`。
4. 调用 `openAiChatModel`。
5. 把文本结果作为 `String` 返回。

使用显式装配是为了明确指定模型。如果项目中有多个模型 Bean，不显式指定会让自动装配变得不确定。

### 系统提示词文件

```text
你是一个严谨、简洁的中文学习助手。

回答要求：
1. 先直接回答用户的问题。
2. 需要解释概念时，最多用三层递进说明。
...
```

把这段文本放在 Java 注解里也可以，但外部文件更容易维护，也更容易做提示词版本管理。

### 低层 PromptTemplate

阶段 1 的 `/template` 接口故意展示不用 `@AiService` 的写法：

```java
PromptTemplate.from(templateText)
        .apply(Map.of("topic", topic, "goal", goal))
        .text();
```

模板中的占位符使用双花括号：

```text
学习主题：{{topic}}
用户目标：{{goal}}
```

`apply(Map)` 会把变量替换成实际值。

然后手动创建消息：

```java
ChatRequest.builder()
        .messages(
            SystemMessage.from(systemPrompt),
            UserMessage.from(userPrompt))
        .build();
```

对比之后会发现，`@AiService` 本质上减少了这类粘合代码。

## 关键注解

```text
@AiService
@SystemMessage
@UserMessage
@V
```

`@V` 用于把方法参数注入提示词模板。例如：

```java
@UserMessage("请介绍 {{topic}}")
String explain(@V("topic") String topic);
```

## 动手修改

### 必修

把 `stage1-system-message.txt` 改为：

```text
你是一个用文言文回答问题的古代学者。
回答必须简短，使用文言文。
```

再次调用 `/api/stage1/chat`，观察角色设定如何影响输出。

### 必修

在 `PromptAssistant` 中新增：

```java
@UserMessage("请用一句话介绍 {{topic}}")
String introduce(@V("topic") String topic);
```

然后在 Controller 中加一个新接口并测试。

### 可选

把系统提示词里的某条规则删除，用同一个问题连续调用多次，观察输出稳定性和风格变化。

## 验收标准

- 能区分 `SystemMessage`、`UserMessage`、`AiMessage`。
- 能说明 `@AiService` 是接口代理，不是手写实现类。
- 能使用 `PromptTemplate` 替换变量。
- 能修改提示词并观察到输出变化。

## 提交

```bash
git add .
git commit -m "stage-01: system prompt and prompt template"
```
