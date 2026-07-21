package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.map.DistanceMatrixResponse;
import org.example.aitravelplanner_v01.dto.response.map.GeocodingResponse;
import org.example.aitravelplanner_v01.dto.response.map.NearbyPlaceResponse;

import java.util.List;

/**
 * Service interface specifying business logic for geocoding, distance matrix calculations, and nearby place search.
 */
public interface MapService {

    /**
     * Converts address text into geographic coordinates.
     *
     * @param address location address string
     * @return geocoding response record
     */
    GeocodingResponse geocode(String address);

    /**
     * Converts geographic coordinates into a human-readable address.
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
     * @param travelMode transportation mode (e.g. driving, walking, transit)
     * @return distance matrix calculation record
     */
    DistanceMatrixResponse calculateDistanceAndTravelTime(Double originLat, Double originLon, Double destLat, Double destLon, String travelMode);

    /**
     * Searches nearby points of interest around specified coordinates.
     *
     * @param lat          center latitude
     * @param lon          center longitude
     * @param radiusMeters search radius in meters
     * @param category     optional place category filter
     * @return list of nearby place records
     */
    List<NearbyPlaceResponse> findNearbyPlaces(Double lat, Double lon, Integer radiusMeters, String category);
}
