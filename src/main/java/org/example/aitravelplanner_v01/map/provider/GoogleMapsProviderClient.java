package org.example.aitravelplanner_v01.map.provider;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Default strategy provider implementation for Google Maps API.
 */
@Component("googleMapsProviderClient")
public class GoogleMapsProviderClient implements MapProviderClient {

    @Value("${maps.api-key:mock-google-maps-key}")
    private String apiKey;

    @Override
    public String getProviderName() {
        return "GOOGLE_MAPS";
    }

    @Override
    public GeocodingResponse geocode(String address) {
        String resolvedAddress = (address != null && !address.isBlank()) ? address : "My Khe Beach, Da Nang, Vietnam";
        return new GeocodingResponse(
                resolvedAddress,
                16.0544,
                108.2472,
                "ChIJd8jW9R0LNDERJ39Q0vK8a8w"
        );
    }

    @Override
    public GeocodingResponse reverseGeocode(Double lat, Double lon) {
        Double resolvedLat = (lat != null) ? lat : 16.0544;
        Double resolvedLon = (lon != null) ? lon : 108.2472;
        return new GeocodingResponse(
                "My Khe Beach, Vo Nguyen Giap Street, Da Nang, Vietnam",
                resolvedLat,
                resolvedLon,
                "ChIJd8jW9R0LNDERJ39Q0vK8a8w"
        );
    }

    @Override
    public DistanceMatrixResponse getDistanceAndDuration(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode) {
        String mode = (travelMode != null && !travelMode.isBlank()) ? travelMode : "driving";
        return new DistanceMatrixResponse(
                "Origin Point (Lat: " + originLat + ", Lon: " + originLon + ")",
                "Destination Point (Lat: " + destLat + ", Lon: " + destLon + ")",
                12500.0,
                12.5,
                1200L,
                "20 mins (" + mode + ")"
        );
    }

    @Override
    public List<NearbyPlaceResponse> searchNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category) {
        String placeCategory = (category != null && !category.isBlank()) ? category : "restaurant";
        return List.of(
                new NearbyPlaceResponse("place_01", "Coastal Seafood Restaurant", "Vo Nguyen Giap St", 16.055, 108.248, 4.7, List.of(placeCategory, "food")),
                new NearbyPlaceResponse("place_02", "Beachside Café", "Vo Nguyen Giap St", 16.053, 108.246, 4.5, List.of(placeCategory, "cafe"))
        );
    }
}
