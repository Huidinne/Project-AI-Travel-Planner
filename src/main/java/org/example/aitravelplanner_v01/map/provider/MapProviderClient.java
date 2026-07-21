package org.example.aitravelplanner_v01.map.provider;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;

import java.util.List;

/**
 * Strategy interface for external maps and geocoding provider clients.
 */
public interface MapProviderClient {

    /**
     * Unique provider strategy name (e.g. "GOOGLE_MAPS", "MAPBOX", "OPENSTREETMAP").
     *
     * @return provider key
     */
    String getProviderName();

    /**
     * Converts address string into geographic coordinates.
     *
     * @param address textual location address
     * @return geocoding response record
     */
    GeocodingResponse geocode(String address);

    /**
     * Converts geographic coordinates into human-readable address.
     *
     * @param lat latitude coordinate
     * @param lon longitude coordinate
     * @return reverse geocoding response record
     */
    GeocodingResponse reverseGeocode(Double lat, Double lon);

    /**
     * Calculates distance and travel duration between origin and destination coordinates.
     *
     * @param originLat  origin latitude
     * @param originLon  origin longitude
     * @param destLat    destination latitude
     * @param destLon    destination longitude
     * @param travelMode transportation mode (e.g. "driving", "walking", "transit")
     * @return distance matrix calculation record
     */
    DistanceMatrixResponse getDistanceAndDuration(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode);

    /**
     * Searches nearby places within a radius around coordinates.
     *
     * @param lat          center latitude
     * @param lon          center longitude
     * @param radiusMeters search radius in meters
     * @param category     optional category or keyword filter
     * @return list of nearby place records
     */
    List<NearbyPlaceResponse> searchNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category);
}
