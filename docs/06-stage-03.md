# 06 阶段 3：结构化输出

## 目标

把 LLM 的自由文本转换成 `WeatherInfo` POJO，并理解 LangChain4j 的解析流程。

## 运行

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage3/weather?city=北京'
```

列表输出：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage3/weather-list?cities=北京、上海、杭州'
```

## 需要读的代码

- `src/main/java/com/example/aistudy/stage3/WeatherInfo.java`
- `src/main/java/com/example/aistudy/stage3/WeatherAssistant.java`
- `src/main/java/com/example/aistudy/stage3/Stage3Controller.java`

## 代码拆解

### POJO

```java
public record WeatherInfo(
        @Description("城市中文名称，例如：北京")
        String city,
        @Description("摄氏温度，例如：26.5")
        double temperature,
        @Description("天气状况，例如：晴、多云、小雨")
        String condition,
        @Description("针对该天气给用户的一句话出行建议")
        String advice) {
}
```

`@Description` 会帮助 LangChain4j 生成字段说明。

使用 `record` 是 Java 21 推荐写法，字段不可变，序列化和反序列化简单。

### AI Service 返回 POJO

```java
WeatherInfo getWeather(@UserMessage String city);
```

LangChain4j 发现返回类型不是 `String`，也不是 `ChatResponse`，于是启动结构化输出处理流程。

在 DeepSeek 当前兼容能力下，本项目没有强制声明 JSON Schema，而是通过系统提示词约束输出，再让框架解析 JSON。

系统提示词明确要求：

```text
只能返回一个 JSON 对象
字段必须是 city、temperature、condition、advice
```

模型返回文本后，LangChain4j 使用 JSON Codec 反序列化为 `WeatherInfo`。

### 列表返回

```java
List<WeatherInfo> getWeatherForCities(@UserMessage String cities);
```

返回类型是 `List<WeatherInfo>` 时，框架知道预期结果是一个 JSON 数组。

## 三种结构化输出方式

### 1. Prompt 模式

```text
提示词要求 JSON -> 获得字符串 -> 自己 ObjectMapper.readValue()
```

灵活，但需要自己处理解析错误。

### 2. JSON Schema 模式

使用 `ResponseFormat` 和 `JsonSchema`：

```java
ResponseFormat responseFormat = ResponseFormat.builder()
        .type(ResponseFormatType.JSON)
        .jsonSchema(jsonSchema)
        .build();
```

更可靠，但要求模型和提供商支持 JSON Schema。

### 3. AI Service POJO 模式

```java
WeatherInfo getWeather(String city);
```

代码最少。框架根据模型能力决定具体策略。

## DeepSeek 特别说明

不要把“OpenAI 官方模型支持 JSON Schema”直接等同于“所有 OpenAI 兼容接口都支持”。

本项目先采用最稳妥的组合：

```text
强提示词 + AI Service 自动解析
```

遇到解析失败时，可以进一步增加 `@OutputGuardrails` 做 JSON 校验和重新提示。

## 动手修改

### 必修

把 `temperature` 字段类型从 `double` 改成 `String`，然后重新请求。

观察：

- 是否能正常反序列化。
- 如果出错，异常发生在哪一层。

改回 `double`。

### 必修

新增字段：

```java
@Description("适合出行的时间段")
String bestTime;
```

同步修改提示词，观察模型是否会正确填充。

### 可选

故意让模型输出 Markdown 代码块，观察 LangChain4j 是否能自动剥离 ```json 标记。

## 验收标准

- 能说明 POJO 自动解析不是“保证模型一定正确”，而是减少样板代码。
- 能区分 Prompt 模式、JSON Schema 模式和 AI Service 模式。
- 能解释 `List<WeatherInfo>` 的处理差异。

## 提交

```bash
git add .
git commit -m "stage-03: structured output as WeatherInfo"
```
