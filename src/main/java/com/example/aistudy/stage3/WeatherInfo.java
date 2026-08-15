package com.example.aistudy.stage3;

import dev.langchain4j.model.output.structured.Description;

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
