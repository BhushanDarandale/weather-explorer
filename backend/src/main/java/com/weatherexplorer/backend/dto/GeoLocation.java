package com.weatherexplorer.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GeoLocation(
        String name,
        double latitude,
        double longitude,
        @JsonProperty("country_code") String countryCode
) {
}
