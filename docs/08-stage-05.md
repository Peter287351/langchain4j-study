# 08 阶段 5：工具调用

## 目标

让 LLM 自主决定是否调用本地 Java 方法查询订单状态。

## 运行

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage5/chat?message=订单12345状态如何'
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage5/chat?message=订单99999状态如何'
```

缺少订单号：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage5/chat?message=帮我查一下订单'
```

预期模型会询问订单号，而不是乱猜。

## 需要读的代码

- `src/main/java/com/example/aistudy/stage5/OrderTools.java`
- `src/main/java/com/example/aistudy/stage5/OrderAssistant.java`
- `src/main/java/com/example/aistudy/stage5/Stage5Controller.java`

## 代码拆解

### 工具方法

```java
@Tool("查询指定订单的当前状态；如果订单不存在，返回“未找到订单”")
public String getOrderStatus(
        @P("订单号，例如 12345") String orderId) {
    return ORDERS.getOrDefault(orderId, "未找到订单");
}
```

`@Tool` 的描述很重要。模型根据描述决定何时调用工具。

`@P` 描述参数含义、格式和示例。

### 工具与普通方法的区别

普通方法不会自动暴露给 LLM。

LangChain4j 会从 `@Tool` 方法生成 `ToolSpecification`，其中包含：

```text
name
description
parameters
```

### AI Service 注册工具

```java
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "openAiChatModel",
    tools = "orderTools")
```

`tools = "orderTools"` 对应 `@Component("orderTools")` 的 Bean 名。

### 系统提示词

```java
@SystemMessage("""
        你是订单客服助手。
        只有用户明确给出订单号时，才调用 getOrderStatus 工具。
        如果用户没有给出订单号，先询问订单号，不要猜测。
        """)
```

工具描述给出“能做什么”，系统提示词给出“什么时候该做”。

## 完整的工具调用循环

```text
用户：订单12345状态如何？

LLM 第一轮：
  AiMessage 中没有普通文本
  AiMessage 中有 ToolExecutionRequest(getOrderStatus, orderId=12345)

LangChain4j：
  执行 OrderTools.getOrderStatus("12345")
  得到 "已发货，预计明天送达"

LLM 第二轮收到：
  ToolExecutionResultMessage("已发货，预计明天送达")

LLM 最终：
  "您的订单已经发货..."
```

重要结论：LLM 不能自己执行 Java 方法，它只表达调用意图。

## 动手修改

### 必修

新建 `WeatherTools`：

```java
@Component("weatherTools")
public class WeatherTools {

    @Tool("查询指定城市的天气")
    public String getWeather(@P("城市名") String city) {
        return city + "：晴，25 度";
    }
}
```

把 AI Service 改为：

```java
tools = {"orderTools", "weatherTools"}
```

分别问订单和天气，观察模型是否能选择正确工具。

### 必修

把 `@Tool` 的描述删掉，再问同样的问题，观察模型调用工具的成功率变化。

### 可选

让工具返回一个 JSON 字符串，观察 LLM 如何把结构化工具结果转换为自然语言。

### 可选

给工具增加第二个参数，例如 `customerId`，观察模型如何决定传参。

## 验收标准

- 能说出 `ToolSpecification` 从哪里生成。
- 能说明 LLM 只表达意图、框架执行方法。
- 能写出至少一个带 `@Tool` 和 `@P` 的工具。
- 能解释工具描述为什么影响调用效果。

## 提交

```bash
git add .
git commit -m "stage-05: tool calling with order status"
```
