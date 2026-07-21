package org.example.aitravelplanner_v01.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.entity.*;
import org.example.aitravelplanner_v01.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Automatic Database Seeder populating realistic demo data on application startup.
 * Guarantees that the UI and API endpoints are fully populated with diverse domestic and international destinations.
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CountryRepository countryRepository;
    private final CityRepository cityRepository;
    private final CategoryRepository categoryRepository;
    private final DestinationRepository destinationRepository;
    private final DestinationImageRepository destinationImageRepository;
    private final ReviewRepository reviewRepository;
    private final TripRepository tripRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking database seeding status...");

        // 1. Seed Roles
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").description("Standard Traveler User").build()));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").description("System Administrator").build()));

        // 2. Seed Users
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .email("admin@aitravelplanner.com")
                    .passwordHash(passwordEncoder.encode("Admin@123456"))
                    .firstName("System")
                    .lastName("Admin")
                    .phoneNumber("+84900000001")
                    .address("123 Admin Boulevard, Hanoi")
                    .timezone("Asia/Ho_Chi_Minh")
                    .preferredCurrency("USD")
                    .preferredLanguage("en")
                    .isActive(true)
                    .isEmailVerified(true)
                    .build();
            admin.getRoles().add(adminRole);
            admin.getRoles().add(userRole);
            userRepository.save(admin);

            User traveler = User.builder()
                    .email("user@aitravelplanner.com")
                    .passwordHash(passwordEncoder.encode("User@123456"))
                    .firstName("John")
                    .lastName("Traveler")
                    .phoneNumber("+84900000002")
                    .address("456 Explorer Avenue, Da Nang")
                    .timezone("Asia/Ho_Chi_Minh")
                    .preferredCurrency("USD")
                    .preferredLanguage("en")
                    .isActive(true)
                    .isEmailVerified(true)
                    .build();
            traveler.getRoles().add(userRole);
            userRepository.save(traveler);
        }

        // 3. Seed Countries
        Country vn = countryRepository.findByName("Vietnam")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Vietnam").countryCode("VN").description("Land of natural wonder, rich history, and vibrant culinary culture.").build()));
        Country jp = countryRepository.findByName("Japan")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Japan").countryCode("JP").description("Harmonious mix of ancient tradition and futuristic innovation.").build()));
        Country fr = countryRepository.findByName("France")
                .orElseGet(() -> countryRepository.save(Country.builder().name("France").countryCode("FR").description("Global center of art, fashion, gastronomy, and culture.").build()));
        Country id = countryRepository.findByName("Indonesia")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Indonesia").countryCode("ID").description("Tropical archipelago of islands, nature and deep spiritual cultures.").build()));
        Country sg = countryRepository.findByName("Singapore")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Singapore").countryCode("SG").description("Modern city-state known for architectural wonders and shopping.").build()));
        Country th = countryRepository.findByName("Thailand")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Thailand").countryCode("TH").description("Land of smiles, rich street food, and stunning golden temples.").build()));
        Country au = countryRepository.findByName("Australia")
                .orElseGet(() -> countryRepository.save(Country.builder().name("Australia").countryCode("AU").description("The Land Down Under with unique wildlife and stunning coastlines.").build()));
        Country us = countryRepository.findByName("United States")
                .orElseGet(() -> countryRepository.save(Country.builder().name("United States").countryCode("US").description("Diverse regions featuring global landmarks and bustling cities.").build()));

        // 4. Seed Cities
        City daNang = cityRepository.findByCountryIdAndName(vn.getId(), "Da Nang").orElseGet(() -> cityRepository.save(City.builder().name("Da Nang").country(vn).description("Coastal city known for sandy beaches and Marble Mountains.").build()));
        City hanoi = cityRepository.findByCountryIdAndName(vn.getId(), "Hanoi").orElseGet(() -> cityRepository.save(City.builder().name("Hanoi").country(vn).description("Capital city of Vietnam with century-old architecture.").build()));
        City hue = cityRepository.findByCountryIdAndName(vn.getId(), "Hue").orElseGet(() -> cityRepository.save(City.builder().name("Hue").country(vn).description("Imperial capital with ancient tombs and historical citadels.").build()));
        City sapa = cityRepository.findByCountryIdAndName(vn.getId(), "Sapa").orElseGet(() -> cityRepository.save(City.builder().name("Sapa").country(vn).description("Misty northern town of terraced fields and Fanxipan peak.").build()));
        City phuQuoc = cityRepository.findByCountryIdAndName(vn.getId(), "Phu Quoc").orElseGet(() -> cityRepository.save(City.builder().name("Phu Quoc").country(vn).description("Tropical island paradise with pristine beaches and pearl farms.").build()));
        City hoiAn = cityRepository.findByCountryIdAndName(vn.getId(), "Hoi An").orElseGet(() -> cityRepository.save(City.builder().name("Hoi An").country(vn).description("Lantern-lit historic port town on the central coast.").build()));
        City nhaTrang = cityRepository.findByCountryIdAndName(vn.getId(), "Nha Trang").orElseGet(() -> cityRepository.save(City.builder().name("Nha Trang").country(vn).description("Coastal hub for scuba diving, sailing, and beach resorts.").build()));
        City daLat = cityRepository.findByCountryIdAndName(vn.getId(), "Da Lat").orElseGet(() -> cityRepository.save(City.builder().name("Da Lat").country(vn).description("Cool highland retreat with pine forests and French villas.").build()));
        City ninhBinh = cityRepository.findByCountryIdAndName(vn.getId(), "Ninh Binh").orElseGet(() -> cityRepository.save(City.builder().name("Ninh Binh").country(vn).description("Karst landscape called the Ha Long Bay on land.").build()));
        
        City tokyo = cityRepository.findByCountryIdAndName(jp.getId(), "Tokyo").orElseGet(() -> cityRepository.save(City.builder().name("Tokyo").country(jp).description("Bustling metropolis combining skyscrapers and historic temples.").build()));
        City kyoto = cityRepository.findByCountryIdAndName(jp.getId(), "Kyoto").orElseGet(() -> cityRepository.save(City.builder().name("Kyoto").country(jp).description("Cultural heart of Japan with thousands of shrines and temples.").build()));
        
        City paris = cityRepository.findByCountryIdAndName(fr.getId(), "Paris").orElseGet(() -> cityRepository.save(City.builder().name("Paris").country(fr).description("The City of Light, world famous for landmarks and romance.").build()));
        City nice = cityRepository.findByCountryIdAndName(fr.getId(), "Nice").orElseGet(() -> cityRepository.save(City.builder().name("Nice").country(fr).description("Charming resort city of the blue French Riviera coast.").build()));
        
        City bali = cityRepository.findByCountryIdAndName(id.getId(), "Bali").orElseGet(() -> cityRepository.save(City.builder().name("Bali").country(id).description("Indonesian island famous for forested volcanic mountains and beaches.").build()));
        City singapore = cityRepository.findByCountryIdAndName(sg.getId(), "Singapore").orElseGet(() -> cityRepository.save(City.builder().name("Singapore").country(sg).description("Cosmopolitan garden city-state.").build()));
        City bangkok = cityRepository.findByCountryIdAndName(th.getId(), "Bangkok").orElseGet(() -> cityRepository.save(City.builder().name("Bangkok").country(th).description("Vibrant capital of Thailand famous for ornate temples.").build()));
        City sydney = cityRepository.findByCountryIdAndName(au.getId(), "Sydney").orElseGet(() -> cityRepository.save(City.builder().name("Sydney").country(au).description("Australia's largest city with iconic harbor view.").build()));
        City newYork = cityRepository.findByCountryIdAndName(us.getId(), "New York").orElseGet(() -> cityRepository.save(City.builder().name("New York").country(us).description("World financial and cultural hub with Times Square.").build()));

        // 5. Seed Categories
        Category beachCat = categoryRepository.findBySlug("beach-coastal").orElseGet(() -> categoryRepository.save(Category.builder().name("Beach & Coastal").slug("beach-coastal").iconUrl("fa-umbrella-beach").build()));
        Category cultureCat = categoryRepository.findBySlug("cultural-heritage").orElseGet(() -> categoryRepository.save(Category.builder().name("Cultural & Heritage").slug("cultural-heritage").iconUrl("fa-landmark").build()));
        Category foodCat = categoryRepository.findBySlug("food-culinary").orElseGet(() -> categoryRepository.save(Category.builder().name("Food & Culinary").slug("food-culinary").iconUrl("fa-utensils").build()));
        Category natureCat = categoryRepository.findBySlug("mountain-nature").orElseGet(() -> categoryRepository.save(Category.builder().name("Mountain & Nature").slug("mountain-nature").iconUrl("fa-mountain").build()));

        // 6. Seed Destinations Idempotently
        seedDestination("Ha Long Bay Emerald Waters", "ha-long-bay-emerald-waters",
                "UNESCO World Heritage Site featuring thousands of limestone karsts.",
                "Ha Long Bay is located in northeastern Vietnam, famous for its emerald waters and thousands of towering limestone islands topped by rainforests.",
                150.0, 4.9, 120, true, true, 20.9101, 107.1839, hanoi, List.of(natureCat, beachCat), "/images/halong.jpg");

        seedDestination("Ba Na Hills & Golden Bridge", "ba-na-hills-golden-bridge",
                "Iconic hilltop resort featuring the famous hands Golden Bridge.",
                "Sun World Ba Na Hills features the iconic Golden Bridge held by giant stone hands, cable car rides offering panoramic mountain views.",
                85.0, 4.8, 320, true, true, 15.9967, 107.9868, daNang, List.of(cultureCat, natureCat), "/images/banahills.jpg");

        seedDestination("Eiffel Tower & Seine Cruise", "eiffel-tower-seine-cruise",
                "World-famous iron lattice tower on the Champ de Mars in Paris.",
                "The Eiffel Tower is a wrought-iron lattice tower on the Champ de Mars in Paris, France.",
                120.0, 4.95, 450, true, true, 48.8584, 2.2945, paris, List.of(cultureCat, foodCat), "/images/eiffel.jpg");

        // --- NEW VIETNAMESE DESTINATIONS ---
        seedDestination("Tràng An Landscape Complex", "trang-an-landscape-complex",
                "Stunning boat cave tours through dramatic limestone karsts.",
                "Tràng An is a scenic area in Ninh Binh province featuring river boat tours through historic caves and temples.",
                45.0, 4.85, 210, true, true, 20.2539, 105.8872, ninhBinh, List.of(natureCat, cultureCat), "");

        seedDestination("Sapa Mountain Terraced Fields", "sapa-mountain-terraces",
                "Breathtaking rice terraces in the misty hills of northern Vietnam.",
                "Explore the iconic Fansipan peak, trek through ethnic minority villages, and view emerald green terraced rice fields.",
                70.0, 4.75, 185, true, true, 22.3364, 103.8438, sapa, List.of(natureCat, cultureCat), "");

        seedDestination("Phú Quốc Sunset Beach Tour", "phu-quoc-sunset-beach",
                "Pristine white sand beaches and tropical island sunsets.",
                "Relax at Sao Beach, visit pearl farming villages, and experience local night food markets at Dinh Cau.",
                110.0, 4.9, 290, true, true, 10.2899, 103.9840, phuQuoc, List.of(beachCat, foodCat), "");

        seedDestination("Hội An Ancient Town Lanterns", "hoi-an-ancient-town-lanterns",
                "Beautiful historic architecture and colorful silk lanterns.",
                "Hội An Ancient Town is an exceptionally well-preserved example of a Southeast Asian trading port from the 15th to 19th century.",
                50.0, 4.88, 380, true, true, 15.8801, 108.3380, hoiAn, List.of(cultureCat, foodCat), "");

        seedDestination("Nha Trang Coral Island Tour", "nha-trang-coral-island",
                "Sparkling coastal beaches, snorkeling and fresh seafood.",
                "Famous beach destination with top-class scuba diving, island hopping, and therapeutic mud bath spas.",
                80.0, 4.65, 140, true, false, 12.2388, 109.1967, nhaTrang, List.of(beachCat, natureCat), "");

        seedDestination("Đà Lạt Valley of Love", "da-lat-valley-of-love",
                "Romantic pine forest valleys, waterfalls, and flower gardens.",
                "Enjoy the cool highland climate of Da Lat, visit historic French villas, and explore clay tunnel exhibits.",
                60.0, 4.7, 195, true, false, 11.9404, 108.4583, daLat, List.of(natureCat, cultureCat), "");

        seedDestination("Huế Imperial Palace Tour", "hue-imperial-palace",
                "Explore the forbidden city of the historic Nguyen Dynasty.",
                "The Imperial City of Huế features stunning royal tombs, ancient palaces, and historic dragon boats on the Perfume River.",
                55.0, 4.82, 230, true, true, 16.4637, 107.5909, hue, List.of(cultureCat, foodCat), "");

        // --- NEW INTERNATIONAL DESTINATIONS ---
        seedDestination("Mount Fuji & Cherry Blossoms", "mount-fuji-cherry-blossoms",
                "Japan's legendary volcanic peak surrounded by sakura trees.",
                "Breathtaking landscapes at Lake Kawaguchiko viewing the snow-capped Mount Fuji surrounded by blooming cherry blossoms.",
                220.0, 4.97, 680, true, true, 35.3606, 138.7274, tokyo, List.of(natureCat, cultureCat), "");

        seedDestination("Tokyo Shibuya Crossing & Lights", "tokyo-shibuya-crossing",
                "Experience the world's busiest pedestrian crossing intersection.",
                "Neon-lit central Tokyo exploration featuring high-tech arcade towers, sushi bars, and modern fashion boutiques.",
                180.0, 4.88, 590, true, true, 35.6580, 139.7016, tokyo, List.of(cultureCat, foodCat), "");

        seedDestination("Kyoto Golden Pavilion Shrine", "kyoto-golden-pavilion",
                "Zen Buddhist temple covered in brilliant gold leaf panels.",
                "Fushimi Inari Shrine walking path with thousands of red torii gates and peaceful traditional rock gardens.",
                140.0, 4.92, 420, true, true, 35.0394, 135.7292, kyoto, List.of(cultureCat, natureCat), "");

        seedDestination("Louvre Museum Grand Art Tour", "louvre-museum-art-tour",
                "World's largest museum housing the famous Mona Lisa.",
                "Detailed gallery tour of the historic Louvre Palace viewing masterpiece paintings, antiquities and sculptures.",
                95.0, 4.9, 510, true, true, 48.8606, 2.3376, paris, List.of(cultureCat, foodCat), "");

        seedDestination("Nice French Riviera Walk", "nice-french-riviera-walk",
                "Azure blue coastal beaches and charming old town cafes.",
                "Walk along the famous Promenade des Anglais, swim in the Mediterranean Sea, and eat authentic Nicoise salad.",
                190.0, 4.8, 270, true, false, 43.7102, 7.2620, nice, List.of(beachCat, natureCat), "");

        seedDestination("Bali Ubud Forest Terraces", "bali-ubud-forest-terraces",
                "Tropical rainforest sanctuary, temples and green rice fields.",
                "Ubud Monkey Forest exploration, sacred water purification temples, and iconic giant jungle swings.",
                130.0, 4.85, 340, true, true, -8.5069, 115.2625, bali, List.of(natureCat, beachCat), "");

        seedDestination("Singapore Marina Bay Sands", "singapore-marina-bay-sands",
                "Iconic skyline featuring sky-park pools and botanical domes.",
                "Gardens by the Bay supertree lights, high-end shopping canals, and futuristic architectural installations.",
                250.0, 4.94, 720, true, true, 1.2847, 103.8610, singapore, List.of(cultureCat, beachCat), "");

        seedDestination("Bangkok Grand Palace Temples", "bangkok-grand-palace-temples",
                "Spectacular golden temples and historic floating markets.",
                "Explore the Wat Phra Kaew, ride a long-tail canal boat, and enjoy spicy authentic Pad Thai street food.",
                85.0, 4.78, 410, true, true, 13.7500, 100.4913, bangkok, List.of(cultureCat, foodCat), "");

        seedDestination("Sydney Opera House Harbor Tour", "sydney-opera-house-harbor",
                "Stunning sail-shaped architecture and Harbor Bridge vistas.",
                "Guided tour of the world-famous performance halls, coastal ferry cruises, and fresh seafood dining.",
                210.0, 4.91, 530, true, true, -33.8568, 151.2153, sydney, List.of(cultureCat, beachCat), "");

        seedDestination("New York Times Square Walk", "new-york-times-square",
                "Bustling bright neon billboards, Broadway, and Central Park.",
                "Experience the energy of midtown Manhattan, view standard skyscraper observation decks, and walk through green park trails.",
                290.0, 4.82, 810, true, true, 40.7580, -73.9855, newYork, List.of(cultureCat, foodCat), "");

        // 7. Seed Trip & Review
        if (tripRepository.count() == 0) {
            User traveler = userRepository.findByEmail("user@aitravelplanner.com").orElse(null);
            Destination dbHaLong = destinationRepository.findBySlug("ha-long-bay-emerald-waters").orElse(null);
            if (traveler != null && dbHaLong != null) {
                Trip demoTrip = Trip.builder()
                        .user(traveler)
                        .title("Vietnam Summer Expedition 2026")
                        .description("Explore Vietnam's top landmarks from Hanoi to Da Nang.")
                        .startDate(LocalDate.now().plusDays(10))
                        .endDate(LocalDate.now().plusDays(17))
                        .status(TripStatus.PLANNED)
                        .build();

                TripDay day1 = TripDay.builder().trip(demoTrip).dayIndex(1).date(LocalDate.now().plusDays(10)).title("Arrival & Cruise").build();
                TripActivity act1 = TripActivity.builder()
                        .tripDay(day1)
                        .destination(dbHaLong)
                        .customTitle("Ha Long Bay Junk Cruise")
                        .sequenceOrder(1)
                        .estimatedCost(new BigDecimal("150.00"))
                        .notes("Included in itinerary")
                        .build();

                day1.getActivities().add(act1);
                demoTrip.getTripDays().add(day1);
                tripRepository.save(demoTrip);

                reviewRepository.save(Review.builder().user(traveler).destination(dbHaLong).rating(5.0).comment("Breathtaking views and smooth boat tour! Highly recommended!").build());
            }
        }

        log.info("Demo data seeding completed successfully! Seeded {} destinations, {} categories, {} users.",
                destinationRepository.count(), categoryRepository.count(), userRepository.count());
    }

    private void seedDestination(String title, String slug, String shortDesc, String detailedDesc,
                                 double priceUsd, double rating, int reviewCount, boolean isPopular, boolean isFeatured,
                                 double lat, double lon, City city, List<Category> categories, String primaryImg) {
        
        if (destinationRepository.findBySlug(slug).isPresent()) {
            return; // Skip if already seeded to prevent duplicate key violations
        }

        Destination dest = Destination.builder()
                .title(title)
                .slug(slug)
                .shortDescription(shortDesc)
                .detailedDescription(detailedDesc)
                .averagePrice(new BigDecimal(priceUsd))
                .rating(rating)
                .reviewCount(reviewCount)
                .isPopular(isPopular)
                .isFeatured(isFeatured)
                .latitude(lat)
                .longitude(lon)
                .city(city)
                .build();

        dest.getCategories().addAll(categories);
        dest = destinationRepository.save(dest);

        // Seed image if provided
        if (primaryImg != null && !primaryImg.isBlank()) {
            destinationImageRepository.save(DestinationImage.builder()
                    .destination(dest)
                    .imageUrl(primaryImg)
                    .caption(title)
                    .isPrimary(true)
                    .build());
        }
    }
}
