package com.example.aistudy.stage3;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import java.util.List;

@AiService(wiringMode = dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT, chatModel = "openAiChatModel")
public interface WeatherAssistant {

    @SystemMessage("""
            你是一个天气信息结构化提取器。

            只能返回一个 JSON 对象，不要使用 Markdown，不要输出解释文字。
            JSON 字段必须是：
            city: 字符串
            temperature: 数字，表示摄氏度
            condition: 字符串，表示天气状况
            advice: 字符串，表示一句出行建议

            如果没有真实数据，请根据常识给出合理、一致的示例结果，但不要编造来源。
            """)
    WeatherInfo getWeather(@UserMessage String city);

    @SystemMessage("""
            你是一个天气信息结构化提取器。

            用户会给出一个或多个城市。只能返回 JSON 数组，不要使用 Markdown，不要输出解释文字。
            数组中的每个元素必须包含 city、temperature、condition、advice 四个字段。
            """)
    List<WeatherInfo> getWeatherForCities(@UserMessage String cities);
}
