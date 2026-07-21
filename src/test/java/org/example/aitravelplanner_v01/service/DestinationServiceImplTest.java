package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.DestinationDetailResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.DestinationMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.service.impl.DestinationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DestinationServiceImplTest {

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private DestinationMapper destinationMapper;

    @InjectMocks
    private DestinationServiceImpl destinationService;

    private Destination destination;
    private DestinationSummaryResponse summaryResponse;
    private DestinationDetailResponse detailResponse;

    @BeforeEach
    void setUp() {
        Country country = Country.builder().id(1L).name("Vietnam").countryCode("VN").build();
        City city = City.builder().id(10L).name("Da Nang").country(country).build();

        destination = Destination.builder()
                .id(100L)
                .title("Ha Long Bay")
                .slug("ha-long-bay")
                .shortDescription("Famous limestone karsts")
                .detailedDescription("Full detailed guide to Ha Long Bay")
                .averagePrice(new BigDecimal("50.00"))
                .rating(4.8)
                .reviewCount(120)
                .isPopular(true)
                .isFeatured(true)
                .city(city)
                .build();

        summaryResponse = new DestinationSummaryResponse(
                100L, "Ha Long Bay", "ha-long-bay", "Famous limestone karsts",
                new BigDecimal("50.00"), 4.8, 120, true, true,
                "/images/halong.jpg", "Da Nang", "Vietnam"
        );

        detailResponse = new DestinationDetailResponse(
                100L, "Ha Long Bay", "ha-long-bay", "Famous limestone karsts",
                "Full detailed guide to Ha Long Bay", new BigDecimal("50.00"), 4.8, 120,
                true, true, 20.97, 107.04, null, List.of(), List.of(), null, null
        );
    }

    @Test
    void searchDestinations_WithAllFilters_ReturnsPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10, Sort.by("rating").descending());
        Page<Destination> destinationPage = new PageImpl<>(List.of(destination), pageable, 1);

        when(destinationRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(destinationPage);
        when(destinationMapper.toDestinationSummaryResponse(destination)).thenReturn(summaryResponse);

        // Act
        Page<DestinationSummaryResponse> result = destinationService.searchDestinations(
                "bay", 1L, 10L, 2L, new BigDecimal("10.00"), new BigDecimal("100.00"), 4.0, pageable
        );

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Ha Long Bay", result.getContent().get(0).title());
        verify(destinationRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getDestinationById_Success() {
        // Arrange
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));
        when(destinationMapper.toDestinationDetailResponse(destination)).thenReturn(detailResponse);

        // Act
        DestinationDetailResponse result = destinationService.getDestinationById(100L);

        // Assert
        assertNotNull(result);
        assertEquals("ha-long-bay", result.slug());
        verify(destinationRepository, times(1)).findById(100L);
    }

    @Test
    void getDestinationById_NotFound() {
        // Arrange
        when(destinationRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> destinationService.getDestinationById(999L));
    }

    @Test
    void getDestinationBySlug_Success() {
        // Arrange
        when(destinationRepository.findBySlug("ha-long-bay")).thenReturn(Optional.of(destination));
        when(destinationMapper.toDestinationDetailResponse(destination)).thenReturn(detailResponse);

        // Act
        DestinationDetailResponse result = destinationService.getDestinationBySlug("ha-long-bay");

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.id());
        verify(destinationRepository, times(1)).findBySlug("ha-long-bay");
    }

    @Test
    void getPopularDestinations_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 5);
        Page<Destination> destinationPage = new PageImpl<>(List.of(destination), pageable, 1);

        when(destinationRepository.findByIsPopularTrue(pageable)).thenReturn(destinationPage);
        when(destinationMapper.toDestinationSummaryResponse(destination)).thenReturn(summaryResponse);

        // Act
        Page<DestinationSummaryResponse> result = destinationService.getPopularDestinations(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).isPopular());
    }

    @Test
    void getRecommendedDestinations_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 5);
        Page<Destination> destinationPage = new PageImpl<>(List.of(destination), pageable, 1);

        when(destinationRepository.findByIsFeaturedTrue(pageable)).thenReturn(destinationPage);
        when(destinationMapper.toDestinationSummaryResponse(destination)).thenReturn(summaryResponse);

        // Act
        Page<DestinationSummaryResponse> result = destinationService.getRecommendedDestinations(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).isFeatured());
    }
}
