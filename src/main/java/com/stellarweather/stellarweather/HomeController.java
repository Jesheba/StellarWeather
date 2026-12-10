
package com.stellarweather.stellarweather;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final WeatherService weatherService;

    public HomeController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute("theme", "default-theme");

        return "index";
    }

    @GetMapping("/weather")
    public String getWeather(
            @RequestParam("city") String city,
            Model model) {

        Map<String, Object> weather =
                weatherService.getWeather(city);

        List<Map<String, Object>> forecast =
                weatherService.getForecast(city);

        List<Map<String, Object>> hourlyForecast =
                weatherService.getHourlyForecast(city);

        model.addAttribute("city", city);
        model.addAttribute("weather", weather);
        model.addAttribute("forecast", forecast);
        model.addAttribute("hourlyForecast", hourlyForecast);
        model.addAttribute("theme", "default-theme");

        if (weather != null) {

            int code =
                    ((Number) weather.get("weather_code")).intValue();

            String description =
                    weatherService.getWeatherDescription(code);

            String icon =
                    weatherService.getWeatherIcon(code);

            model.addAttribute("description", description);
            model.addAttribute("icon", icon);

            String theme;

            if (code == 0 || code == 1) {
                theme = "sunny-theme";
            }
            else if (code == 2 || code == 3) {
                theme = "cloudy-theme";
            }
            else if (code == 45 || code == 48) {
                theme = "foggy-theme";
            }
            else if (code >= 51 && code <= 82) {
                theme = "rainy-theme";
            }
            else if (code >= 95 && code <= 99) {
                theme = "stormy-theme";
            }
            else {
                theme = "default-theme";
            }

            model.addAttribute("theme", theme);
        }

        return "index";
    }
}
