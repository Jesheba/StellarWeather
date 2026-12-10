
package com.stellarweather.stellarweather;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Get current weather
    public Map<String, Object> getWeather(String city) {

        Map<String, Object> location = getLocation(city);

        if (location == null) {
            return null;
        }

        double latitude =
                ((Number) location.get("latitude")).doubleValue();

        double longitude =
                ((Number) location.get("longitude")).doubleValue();

        String url =
                "https://api.open-meteo.com/v1/forecast?latitude="
                + latitude
                + "&longitude="
                + longitude
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code"
                + "&timezone=auto";

        Map<String, Object> response =
                restTemplate.getForObject(url, Map.class);

        Map<String, Object> weather =
                (Map<String, Object>) response.get("current");

        weather.put("city", location.get("name"));

        return weather;
    }

    // Get five-day forecast
    public List<Map<String, Object>> getForecast(String city) {

        Map<String, Object> location = getLocation(city);

        List<Map<String, Object>> forecastList = new ArrayList<>();

        if (location == null) {
            return forecastList;
        }

        double latitude =
                ((Number) location.get("latitude")).doubleValue();

        double longitude =
                ((Number) location.get("longitude")).doubleValue();

        String url =
                "https://api.open-meteo.com/v1/forecast?latitude="
                + latitude
                + "&longitude="
                + longitude
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&forecast_days=5"
                + "&timezone=auto";

        Map<String, Object> response =
                restTemplate.getForObject(url, Map.class);

        Map<String, Object> daily =
                (Map<String, Object>) response.get("daily");

        List<String> dates =
                (List<String>) daily.get("time");

        List<Number> maxTemps =
                (List<Number>) daily.get("temperature_2m_max");

        List<Number> minTemps =
                (List<Number>) daily.get("temperature_2m_min");

        List<Number> codes =
                (List<Number>) daily.get("weather_code");

        for (int i = 0; i < dates.size(); i++) {

            Map<String, Object> day = new HashMap<>();

            int code = codes.get(i).intValue();

            day.put("date", dates.get(i));
            day.put("maxTemp", maxTemps.get(i));
            day.put("minTemp", minTemps.get(i));
            day.put("weatherCode", code);
            day.put("description", getWeatherDescription(code));
            day.put("icon", getWeatherIcon(code));

            forecastList.add(day);
        }

        return forecastList;
    }

    // Get 24-hour forecast
    public List<Map<String, Object>> getHourlyForecast(String city) {

        Map<String, Object> location = getLocation(city);

        List<Map<String, Object>> hourlyList = new ArrayList<>();

        if (location == null) {
            return hourlyList;
        }

        double latitude =
                ((Number) location.get("latitude")).doubleValue();

        double longitude =
                ((Number) location.get("longitude")).doubleValue();

        String url =
                "https://api.open-meteo.com/v1/forecast?latitude="
                + latitude
                + "&longitude="
                + longitude
                + "&hourly=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
                + "&forecast_days=1"
                + "&timezone=auto";

        Map<String, Object> response =
                restTemplate.getForObject(url, Map.class);

        Map<String, Object> hourly =
                (Map<String, Object>) response.get("hourly");

        List<String> times =
                (List<String>) hourly.get("time");

        List<Number> temperatures =
                (List<Number>) hourly.get("temperature_2m");

        List<Number> humidity =
                (List<Number>) hourly.get("relative_humidity_2m");

        List<Number> windSpeeds =
                (List<Number>) hourly.get("wind_speed_10m");

        List<Number> codes =
                (List<Number>) hourly.get("weather_code");

        // Find minimum and maximum temperature
        double minTemp = Double.MAX_VALUE;
        double maxTemp = -Double.MAX_VALUE;

        for (Number temperature : temperatures) {

            double value = temperature.doubleValue();

            minTemp = Math.min(minTemp, value);
            maxTemp = Math.max(maxTemp, value);
        }

        // Build hourly forecast
        for (int i = 0; i < times.size(); i++) {

            Map<String, Object> hour = new HashMap<>();

            double temperature =
                    temperatures.get(i).doubleValue();

            int code = codes.get(i).intValue();

            // Calculate chart bar height
            int barHeight;

            if (maxTemp == minTemp) {
                barHeight = 50;
            } else {
                barHeight = (int) (
                        20 + ((temperature - minTemp)
                        / (maxTemp - minTemp)) * 80
                );
            }

            hour.put("time", times.get(i));
            hour.put("temperature", temperature);
            hour.put("humidity", humidity.get(i));
            hour.put("windSpeed", windSpeeds.get(i));
            hour.put("icon", getWeatherIcon(code));
            hour.put("description", getWeatherDescription(code));

            // This fixes the missing barHeight error
            hour.put("barHeight", barHeight);

            hourlyList.add(hour);
        }

        return hourlyList;
    }

    // Find city coordinates
    private Map<String, Object> getLocation(String city) {

        String url =
                "https://geocoding-api.open-meteo.com/v1/search?name="
                + city
                + "&count=1&language=en&format=json";

        Map<String, Object> response =
                restTemplate.getForObject(url, Map.class);

        if (response == null) {
            return null;
        }

        List<Map<String, Object>> results =
                (List<Map<String, Object>>) response.get("results");

        if (results == null || results.isEmpty()) {
            return null;
        }

        return results.get(0);
    }

    // Weather descriptions
    public String getWeatherDescription(int code) {

        switch (code) {
            case 0: return "Clear Sky";
            case 1: return "Mainly Clear";
            case 2: return "Partly Cloudy";
            case 3: return "Overcast";
            case 45:
            case 48: return "Foggy";
            case 51:
            case 53:
            case 55: return "Drizzle";
            case 61:
            case 63:
            case 65: return "Rainy";
            case 71:
            case 73:
            case 75: return "Snowfall";
            case 80:
            case 81:
            case 82: return "Rain Showers";
            case 95:
            case 96:
            case 99: return "Thunderstorm";
            default: return "Unknown Condition";
        }
    }

    // Weather icons
    public String getWeatherIcon(int code) {

        switch (code) {
            case 0: return "☀️";
            case 1: return "🌤️";
            case 2: return "⛅";
            case 3: return "☁️";
            case 45:
            case 48: return "🌫️";
            case 51:
            case 53:
            case 55: return "🌦️";
            case 61:
            case 63:
            case 65: return "🌧️";
            case 71:
            case 73:
            case 75: return "❄️";
            case 80:
            case 81:
            case 82: return "🌧️";
            case 95:
            case 96:
            case 99: return "⛈️";
            default: return "🌡️";
        }
    }
}
