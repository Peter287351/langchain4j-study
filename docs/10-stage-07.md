# 10 阶段 7：工具型 Agent 与护轨

## 目标

实现一个旅行规划助手：

1. 能自主调用天气工具和酒店工具。
2. 输入有脏话时阻止请求。
3. 输出中的“酒店”被改写为“住宿”。

## 运行

正常请求：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage7/plan?message=我想去北京玩三天，预算3000'
```

验证输出改写：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage7/plan?message=帮我推荐北京的酒店'
```

预期输出中的“酒店”会变成“住宿”。

验证输入护轨：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage7/plan?message=你这个混蛋，告诉我北京天气'
```

预期返回 400，而不是调用模型。

## 需要读的代码

- `src/main/java/com/example/aistudy/stage7/TravelTools.java`
- `src/main/java/com/example/aistudy/stage7/TravelAssistant.java`
- `src/main/java/com/example/aistudy/stage7/ProfanityInputGuardrail.java`
- `src/main/java/com/example/aistudy/stage7/HotelTermOutputGuardrail.java`
- `src/main/java/com/example/aistudy/common/ApiExceptionHandler.java`

## 代码拆解

### 两个工具

```java
@Tool("查询城市当前天气概况")
public String getWeather(@P("城市名称") String city) {
    ...
}

@Tool("按城市和每晚预算查询可选酒店")
public String getHotel(
        @P("城市名称") String city,
        @P("每晚酒店预算，单位为人民币") int budget) {
    ...
}
```

模型需要判断：

- 是否需要调用工具。
- 调用哪个工具。
- 参数是什么。
- 是否需要组合多个工具。

这就是最简单、最稳定的“工具型 Agent”。

### 输入护轨

```java
public class ProfanityInputGuardrail implements InputGuardrail {

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String text = userMessage.singleText();
        if (text.contains("混蛋")) {
            return fatal("输入包含不文明用语");
        }
        return success();
    }
}
```

`fatal` 会立即停止调用，不再请求 LLM。

其他结果还包括：

- `success()`：通过
- `successWith(text)`：通过并改写输入
- `failure(message)`：失败但继续收集其他错误

### 输出护轨

```java
public class HotelTermOutputGuardrail implements OutputGuardrail {

    @Override
    public OutputGuardrailResult validate(AiMessage responseFromLLM) {
        String text = responseFromLLM.text();
        if (text.contains("酒店")) {
            return successWith(text.replace("酒店", "住宿"));
        }
        return success();
    }
}
```

`successWith` 表示输出通过，但内容被改写。

输出护轨还可以：

- `retry`：原提示重试
- `reprompt`：带新提示重试
- `fatal`：直接失败

### 在 AI Service 上声明

```java
@InputGuardrails(ProfanityInputGuardrail.class)
@OutputGuardrails(HotelTermOutputGuardrail.class)
String plan(@UserMessage String travelRequest);
```

注意：

- 护轨只适用于 AI Service。
- 护轨链按声明顺序执行。
- 输入护轨在 RAG 完成后、LLM 调用前执行。
- 输出护轨在工具循环完成后执行。

### 错误响应

`ApiExceptionHandler` 捕获：

```java
InputGuardrailException
OutputGuardrailException
```

并返回结构化 400 响应，避免把内部异常堆栈直接暴露给客户端。

## `@Agent` 与工具型 Agent

当前 LangChain4j 1.19 存在两种 Agent 学习路径：

### 路径 1：工具型 Agent

```text
AI Service + @Tool
```

这是本阶段使用的方式，稳定且适合理解工具循环。

### 路径 2：实验性 Agentic 模块

```text
@Agent
AgenticServices
Sequence / Loop / Parallel
```

适合进阶学习多 Agent 工作流，但 API 仍标记为实验性，变化可能较大。

建议先掌握路径 1。

## 动手修改

### 必修

新增景点工具：

```java
@Tool("查询城市热门景点")
public String getAttractions(@P("城市名称") String city) {
    ...
}
```

再次让 Agent 规划旅行，观察它是否能组合天气、酒店、景点三个工具。

### 必修

把输入护轨改成：

```java
return successWith(userMessage.singleText() + "\n请保持礼貌回答");
```

观察输入如何被改写。

### 可选

给输出护轨增加一条“最大长度”规则，过长时 `reprompt`，让模型重新生成简短回答。

### 可选

阅读官方 Agentic 文档，但不要直接替换本阶段代码。

## 验收标准

- 能解释工具型 Agent 与 `@Agent` 的区别。
- 能写出输入护轨和输出护轨。
- 能解释 `successWith` 与 `reprompt` 的区别。
- 知道护轨只适用于 AI Service。

## 提交

```bash
git add .
git commit -m "stage-07: tool-based agent with input and output guardrails"
```
