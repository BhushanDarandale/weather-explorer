package com.weatherexplorer.backend.dto;

import java.util.List;

public record GeoSearchResponse(List<GeoLocation> results) {
}
