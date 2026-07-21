package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.DestinationDetailResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.DestinationMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.service.DestinationService;
import org.example.aitravelplanner_v01.specification.DestinationSpecification;
import org.example.aitravelplanner_v01.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service implementation for Destination search, filtering, and detail operations.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinationServiceImpl implements DestinationService {

    private final DestinationRepository destinationRepository;
    private final DestinationMapper destinationMapper;

    @Override
    public Page<DestinationSummaryResponse> searchDestinations(
            String keyword,
            Long countryId,
            Long cityId,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating,
            Pageable pageable
    ) {
        Specification<Destination> spec = DestinationSpecification.filterDestinations(
                keyword, countryId, cityId, categoryId, minPrice, maxPrice, minRating
        );

        Page<Destination> destinationsPage = destinationRepository.findAll(spec, pageable);
        return destinationsPage.map(destinationMapper::toDestinationSummaryResponse);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_DESTINATION_DETAILS, key = "#id")
    public DestinationDetailResponse getDestinationById(Long id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + id));
        return destinationMapper.toDestinationDetailResponse(destination);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_DESTINATION_DETAILS, key = "#slug")
    public DestinationDetailResponse getDestinationBySlug(String slug) {
        Destination destination = destinationRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with slug: " + slug));
        return destinationMapper.toDestinationDetailResponse(destination);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_POPULAR_DESTINATIONS, key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<DestinationSummaryResponse> getPopularDestinations(Pageable pageable) {
        Page<Destination> popularPage = destinationRepository.findByIsPopularTrue(pageable);
        return popularPage.map(destinationMapper::toDestinationSummaryResponse);
    }

    @Override
    public Page<DestinationSummaryResponse> getRecommendedDestinations(Pageable pageable) {
        Page<Destination> recommendedPage = destinationRepository.findByIsFeaturedTrue(pageable);
        return recommendedPage.map(destinationMapper::toDestinationSummaryResponse);
    }
}
