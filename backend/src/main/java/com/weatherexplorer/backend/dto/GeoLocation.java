package com.weatherexplorer.backend.dto;

public record GeoLocation(
        String name,
        double lat,
        double lon,
        String country,
        String state
) {
}
