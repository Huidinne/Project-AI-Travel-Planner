package org.example.aitravelplanner_v01.map.provider;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Strategy provider implementation for Mapbox Search & Matrix API.
 */
@Component("mapboxProviderClient")
public class MapboxProviderClient implements MapProviderClient {

    @Value("${maps.api-key:mock-mapbox-key}")
    private String apiKey;

    @Override
    public String getProviderName() {
        return "MAPBOX";
    }

    @Override
    public GeocodingResponse geocode(String address) {
        return new GeocodingResponse(
                address,
                21.0285,
                105.8542,
                "mapbox_place_123"
        );
    }

    @Override
    public GeocodingResponse reverseGeocode(Double lat, Double lon) {
        return new GeocodingResponse(
                "Hoan Kiem Lake, Hanoi, Vietnam",
                lat,
                lon,
                "mapbox_place_123"
        );
    }

    @Override
    public DistanceMatrixResponse getDistanceAndDuration(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode) {
        return new DistanceMatrixResponse(
                "Origin Point",
                "Destination Point",
                8000.0,
                8.0,
                900L,
                "15 mins"
        );
    }

    @Override
    public List<NearbyPlaceResponse> searchNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category) {
        return List.of(
                new NearbyPlaceResponse("mapbox_01", "Old Quarter Heritage House", "Hang Dao St", 21.03, 105.85, 4.6, List.of("museum", "attraction"))
        );
    }
}
