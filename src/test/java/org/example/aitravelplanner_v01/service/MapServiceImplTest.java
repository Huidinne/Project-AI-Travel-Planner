package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;
import org.example.aitravelplanner_v01.map.provider.GoogleMapsProviderClient;
import org.example.aitravelplanner_v01.map.provider.MapProviderClient;
import org.example.aitravelplanner_v01.map.provider.MapboxProviderClient;
import org.example.aitravelplanner_v01.service.impl.MapServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapServiceImplTest {

    private MapServiceImpl mapService;

    @BeforeEach
    void setUp() {
        List<MapProviderClient> clients = List.of(
                new GoogleMapsProviderClient(),
                new MapboxProviderClient()
        );
        mapService = new MapServiceImpl(clients);
    }

    @Test
    void geocode_Success() {
        GeocodingResponse response = mapService.geocode("My Khe Beach, Da Nang");

        assertNotNull(response);
        assertEquals(16.0544, response.latitude());
        assertEquals(108.2472, response.longitude());
    }

    @Test
    void reverseGeocode_Success() {
        GeocodingResponse response = mapService.reverseGeocode(16.0544, 108.2472);

        assertNotNull(response);
        assertTrue(response.formattedAddress().contains("Da Nang"));
    }

    @Test
    void calculateDistanceAndTravelTime_Success() {
        DistanceMatrixResponse response = mapService.calculateDistanceAndTravelTime(16.05, 108.20, 16.06, 108.22, "driving");

        assertNotNull(response);
        assertEquals(12.5, response.distanceKm());
        assertNotNull(response.durationHumanReadable());
    }

    @Test
    void findNearbyPlaces_Success() {
        List<NearbyPlaceResponse> response = mapService.findNearbyPlaces(16.05, 108.20, 1000, "restaurant");

        assertNotNull(response);
        assertFalse(response.isEmpty());
    }
}
