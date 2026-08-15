package com.example.aistudy.stage7;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component("travelTools")
public class TravelTools {

    @Tool("查询城市当前天气概况，返回适合旅行安排的天气描述")
    public String getWeather(@P("城市名称，例如：北京") String city) {
        return switch (city) {
            case "北京" -> "北京：晴，18 到 27 度，适合户外活动。";
            case "上海" -> "上海：小雨，20 到 24 度，建议携带雨伞。";
            case "杭州" -> "杭州：多云，19 到 26 度，适合逛西湖。";
            case "成都" -> "成都：阴，17 到 24 度，适合市区游览。";
            default -> city + "：多云，18 到 26 度。";
        };
    }

    @Tool("按城市和每晚预算查询可选酒店")
    public String getHotel(
            @P("城市名称") String city,
            @P("每晚酒店预算，单位为人民币") int budget) {
        if (budget < 300) {
            return city + "：预算内可考虑快捷酒店，建议预订前确认交通位置。";
        }
        if (budget < 600) {
            return city + "：推荐靠近市中心的中档商务酒店。";
        }
        return city + "：推荐四星级酒店，含早餐和延迟退房。";
    }
}
