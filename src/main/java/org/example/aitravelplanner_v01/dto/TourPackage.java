package org.example.aitravelplanner_v01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing a Tour Package.
 * Serves both search results, details pages, and breadcrumbs navigation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourPackage {
    private long id;
    private String title;
    private String url;
    private double price;
    private double orig;
    private int days;
    private int nights;
    private double rating;
    private int reviews;
    private String dest;
    private String img;
    private String badge;
    private String badgeColor;

    /**
     * 12-parameter constructor matched by Thymeleaf templates instantiations.
     */
    public TourPackage(long id, String title, String url, double price, double orig,
                       int days, int nights, double rating, int reviews,
                       String dest, String img, String badge) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.price = price;
        this.orig = orig;
        this.days = days;
        this.nights = nights;
        this.rating = rating;
        this.reviews = reviews;
        this.dest = dest;
        this.img = img;
        this.badge = badge;
        this.badgeColor = "primary"; // Default color mapping
    }

    /**
     * Alias getter to resolve label property for breadcrumb rendering.
     *
     * @return the package title
     */
    public String getLabel() {
        return this.title;
    }
}
