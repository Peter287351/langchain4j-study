package com.example.aistudy.stage3;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stage3")
public class Stage3Controller {

    private final WeatherAssistant assistant;

    public Stage3Controller(WeatherAssistant assistant) {
        this.assistant = assistant;
    }

    @GetMapping("/weather")
    public WeatherInfo weather(@RequestParam String city) {
        return assistant.getWeather(city);
    }

    @GetMapping("/weather-list")
    public List<WeatherInfo> weatherList(@RequestParam String cities) {
        return assistant.getWeatherForCities(cities);
    }
}
