package org.example.aitravelplanner_v01.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.example.aitravelplanner_v01.entity.Category;
import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.entity.Destination;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Advanced JPA Specification builder for dynamic destination search and filtering.
 */
public class DestinationSpecification {

    /**
     * Constructs a dynamic {@link Specification} combining keyword search, geographical filters,
     * taxonomy category filters, price range constraints, and rating thresholds.
     *
     * @param keyword    text term matched against title, descriptions, city, country, and category names
     * @param countryId  filter by parent country ID
     * @param cityId     filter by parent city ID
     * @param categoryId filter by tagged category ID
     * @param minPrice   minimum average price threshold
     * @param maxPrice   maximum average price threshold
     * @param minRating  minimum rating threshold (0.0 - 5.0)
     * @return dynamic JPA Specification
     */
    public static Specification<Destination> filterDestinations(
            String keyword,
            Long countryId,
            Long cityId,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Keyword search (title, short description, detailed description, city name, country name, category name)
            if (StringUtils.hasText(keyword)) {
                String searchPattern = "%" + keyword.trim().toLowerCase() + "%";

                Predicate titleLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate shortDescLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("shortDescription")), searchPattern);
                Predicate detailedDescLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("detailedDescription")), searchPattern);

                Join<Destination, City> cityJoin = root.join("city", JoinType.LEFT);
                Join<City, Country> countryJoin = cityJoin.join("country", JoinType.LEFT);
                Predicate cityNameLike = criteriaBuilder.like(criteriaBuilder.lower(cityJoin.get("name")), searchPattern);
                Predicate countryNameLike = criteriaBuilder.like(criteriaBuilder.lower(countryJoin.get("name")), searchPattern);

                Join<Destination, Category> categoryJoin = root.join("categories", JoinType.LEFT);
                Predicate categoryNameLike = criteriaBuilder.like(criteriaBuilder.lower(categoryJoin.get("name")), searchPattern);

                predicates.add(criteriaBuilder.or(titleLike, shortDescLike, detailedDescLike, cityNameLike, countryNameLike, categoryNameLike));
            }

            // 2. Country filter
            if (countryId != null) {
                Join<Destination, City> cityJoin = root.join("city", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(cityJoin.get("country").get("id"), countryId));
            }

            // 3. City filter
            if (cityId != null) {
                predicates.add(criteriaBuilder.equal(root.get("city").get("id"), cityId));
            }

            // 4. Category filter
            if (categoryId != null) {
                Join<Destination, Category> categoryJoin = root.join("categories", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(categoryJoin.get("id"), categoryId));
            }

            // 5. Price range filters
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("averagePrice"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("averagePrice"), maxPrice));
            }

            // 6. Rating threshold filter
            if (minRating != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("rating"), minRating));
            }

            // Ensure distinct results when joining collections
            query.distinct(true);

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
