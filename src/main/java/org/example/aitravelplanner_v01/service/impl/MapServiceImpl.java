package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.map.provider.MapProviderClient;
import org.example.aitravelplanner_v01.service.MapService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of {@link MapService} using Strategy Pattern for external map and geocoding providers.
 */
@Service
public class MapServiceImpl implements MapService {

    private final Map<String, MapProviderClient> providerClients;

    @Value("${maps.provider:GOOGLE_MAPS}")
    private String defaultProviderName;

    public MapServiceImpl(List<MapProviderClient> clients) {
        this.providerClients = clients.stream()
                .collect(Collectors.toMap(c -> c.getProviderName().toUpperCase(), c -> c));
    }

    @Override
    public GeocodingResponse geocode(String address) {
        MapProviderClient client = resolveProviderClient();
        return client.geocode(address);
    }

    @Override
    public GeocodingResponse reverseGeocode(Double lat, Double lon) {
        MapProviderClient client = resolveProviderClient();
        return client.reverseGeocode(lat, lon);
    }

    @Override
    public DistanceMatrixResponse calculateDistanceAndTravelTime(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode) {
        MapProviderClient client = resolveProviderClient();
        return client.getDistanceAndDuration(originLat, originLon, destLat, destLon, travelMode);
    }

    @Override
    public List<NearbyPlaceResponse> findNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category) {
        MapProviderClient client = resolveProviderClient();
        return client.searchNearbyPlaces(lat, lon, radiusMeters, category);
    }

    private MapProviderClient resolveProviderClient() {
        String key = (defaultProviderName != null && !defaultProviderName.isBlank()) ? defaultProviderName.toUpperCase() : "GOOGLE_MAPS";
        MapProviderClient client = providerClients.get(key);
        if (client == null) {
            throw new ResourceNotFoundException("Unsupported Map Provider: " + defaultProviderName + ". Available providers: " + providerClients.keySet());
        }
        return client;
    }
}
