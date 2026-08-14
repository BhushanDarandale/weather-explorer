package com.weatherexplorer.backend.exception;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String city) {
        super("No location found for city '%s'".formatted(city));
    }
}
