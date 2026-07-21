package org.example.aitravelplanner_v01.map.provider;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Strategy provider implementation for OpenStreetMap (Nominatim / OSRM) API.
 */
@Component("openStreetMapProviderClient")
public class OpenStreetMapProviderClient implements MapProviderClient {

    @Override
    public String getProviderName() {
        return "OPENSTREETMAP";
    }

    @Override
    public GeocodingResponse geocode(String address) {
        return new GeocodingResponse(
                address,
                10.8231,
                106.6297,
                "osm_node_456"
        );
    }

    @Override
    public GeocodingResponse reverseGeocode(Double lat, Double lon) {
        return new GeocodingResponse(
                "District 1, Ho Chi Minh City, Vietnam",
                lat,
                lon,
                "osm_node_456"
        );
    }

    @Override
    public DistanceMatrixResponse getDistanceAndDuration(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode) {
        return new DistanceMatrixResponse(
                "Origin Point",
                "Destination Point",
                15000.0,
                15.0,
                1500L,
                "25 mins"
        );
    }

    @Override
    public List<NearbyPlaceResponse> searchNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category) {
        return List.of(
                new NearbyPlaceResponse("osm_01", "Ben Thanh Market", "Le Loi St", 10.77, 106.69, 4.5, List.of("market", "attraction"))
        );
    }
}
