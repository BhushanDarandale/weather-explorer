package com.weatherexplorer.backend.service;

import com.weatherexplorer.backend.dto.GeoLocation;
import com.weatherexplorer.backend.dto.OpenWeatherResponse;
import com.weatherexplorer.backend.dto.WeatherResponse;
import com.weatherexplorer.backend.exception.CityNotFoundException;
import com.weatherexplorer.backend.exception.UpstreamApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class WeatherService {

    private final RestClient restClient;
    private final String geoBaseUrl;
    private final String weatherBaseUrl;
    private final String apiKey;

    public WeatherService(
            RestClient openWeatherRestClient,
            @Value("${openweather.base-url}") String geoBaseUrl,
            @Value("${openweather.weather-url}") String weatherBaseUrl,
            @Value("${openweather.api-key}") String apiKey
    ) {
        this.restClient = openWeatherRestClient;
        this.geoBaseUrl = geoBaseUrl;
        this.weatherBaseUrl = weatherBaseUrl;
        this.apiKey = apiKey;
    }

    public WeatherResponse getCurrentWeather(String city) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OPENWEATHER_API_KEY is not configured on the server");
        }

        GeoLocation location = geocodeCity(city);
        OpenWeatherResponse weather = fetchWeather(location.lat(), location.lon());

        OpenWeatherResponse.Weather firstCondition = weather.weather() == null || weather.weather().isEmpty()
                ? new OpenWeatherResponse.Weather("unknown", "")
                : weather.weather().get(0);

        return new WeatherResponse(
                location.name(),
                location.country(),
                location.lat(),
                location.lon(),
                weather.main().temp(),
                weather.main().feelsLike(),
                weather.main().humidity(),
                weather.wind() == null ? 0 : weather.wind().speed(),
                firstCondition.description(),
                firstCondition.icon()
        );
    }

    private GeoLocation geocodeCity(String city) {
        List<GeoLocation> results;
        try {
            results = restClient.get()
                    .uri(geoBaseUrl + "/direct?q={city}&limit=1&appid={apiKey}", city, apiKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GeoLocation>>() {
                    });
        } catch (RestClientException ex) {
            throw new UpstreamApiException("Failed to reach the OpenWeatherMap geocoding API", ex);
        }

        if (results == null || results.isEmpty()) {
            throw new CityNotFoundException(city);
        }
        return results.get(0);
    }

    private OpenWeatherResponse fetchWeather(double lat, double lon) {
        try {
            return restClient.get()
                    .uri(weatherBaseUrl + "/weather?lat={lat}&lon={lon}&units=metric&appid={apiKey}",
                            lat, lon, apiKey)
                    .retrieve()
                    .body(OpenWeatherResponse.class);
        } catch (RestClientException ex) {
            throw new UpstreamApiException("Failed to reach the OpenWeatherMap weather API", ex);
        }
    }
}
