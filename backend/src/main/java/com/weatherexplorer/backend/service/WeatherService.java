package com.weatherexplorer.backend.service;

import com.weatherexplorer.backend.dto.GeoLocation;
import com.weatherexplorer.backend.dto.GeoSearchResponse;
import com.weatherexplorer.backend.dto.OpenMeteoResponse;
import com.weatherexplorer.backend.dto.WeatherResponse;
import com.weatherexplorer.backend.exception.CityNotFoundException;
import com.weatherexplorer.backend.exception.UpstreamApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class WeatherService {

    private final RestClient restClient;
    private final String geocodingBaseUrl;
    private final String forecastBaseUrl;

    public WeatherService(
            RestClient openMeteoRestClient,
            @Value("${open-meteo.geocoding-url}") String geocodingBaseUrl,
            @Value("${open-meteo.forecast-url}") String forecastBaseUrl
    ) {
        this.restClient = openMeteoRestClient;
        this.geocodingBaseUrl = geocodingBaseUrl;
        this.forecastBaseUrl = forecastBaseUrl;
    }

    public WeatherResponse getCurrentWeather(String city) {
        GeoLocation location = geocodeCity(city);
        OpenMeteoResponse.Current current = fetchWeather(location.latitude(), location.longitude()).current();

        WeatherCodeMapper.Condition condition =
                WeatherCodeMapper.describe(current.weatherCode(), current.isDay() == 1);

        return new WeatherResponse(
                location.name(),
                location.countryCode(),
                location.latitude(),
                location.longitude(),
                current.temperature(),
                current.feelsLike(),
                current.humidity(),
                current.windSpeed(),
                condition.description(),
                condition.icon()
        );
    }

    private GeoLocation geocodeCity(String city) {
        GeoSearchResponse response;
        try {
            response = restClient.get()
                    .uri(geocodingBaseUrl + "/search?name={city}&count=1&language=en&format=json", city)
                    .retrieve()
                    .body(GeoSearchResponse.class);
        } catch (RestClientException ex) {
            throw new UpstreamApiException("Failed to reach the Open-Meteo geocoding API", ex);
        }

        if (response == null || response.results() == null || response.results().isEmpty()) {
            throw new CityNotFoundException(city);
        }
        return response.results().get(0);
    }

    private OpenMeteoResponse fetchWeather(double latitude, double longitude) {
        try {
            return restClient.get()
                    .uri(forecastBaseUrl + "/forecast?latitude={latitude}&longitude={longitude}"
                            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code,is_day"
                            + "&timezone=auto",
                            latitude, longitude)
                    .retrieve()
                    .body(OpenMeteoResponse.class);
        } catch (RestClientException ex) {
            throw new UpstreamApiException("Failed to reach the Open-Meteo forecast API", ex);
        }
    }
}
