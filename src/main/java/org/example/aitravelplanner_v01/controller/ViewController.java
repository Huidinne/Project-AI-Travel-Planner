package org.example.aitravelplanner_v01.controller;

import org.example.aitravelplanner_v01.dto.TourPackage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller serving the Thymeleaf frontend web views.
 * Routes public and secured web paths to their corresponding templates.
 */
@Controller
public class ViewController {

    private static final List<TourPackage> DUMMY_PACKAGES = List.of(
        new TourPackage(1L, "Bali Paradise Escape", null, 1299.0, 1599.0, 7, 6, 4.8, 328, "Bali, Indonesia", "1537996194471-e657df975ab4", "Best Seller"),
        new TourPackage(2L, "Paris Romantic Getaway", null, 1899.0, 2199.0, 5, 4, 4.9, 154, "Paris, France", "1502602898655-46b0994133b8", "Popular"),
        new TourPackage(3L, "Greek Island Dream", null, 2533.0, 2663.0, 8, 7, 4.7, 98, "Santorini, Greece", "1533104189397-12f5cecd285c", "Featured"),
        new TourPackage(4L, "Tokyo Culture Quest", null, 2199.0, 2499.0, 7, 6, 4.6, 210, "Tokyo, Japan", "1503899036084-c55cdd92da26", "Top Rated"),
        new TourPackage(5L, "Rome Historic Walk", null, 1499.0, 1799.0, 6, 5, 4.8, 187, "Rome, Italy", "1552832230-10f3a1645b27", "Discount"),
        new TourPackage(6L, "Maldives Luxury Escape", null, 3499.0, 3999.0, 6, 5, 4.9, 84, "Maldives", "1514282401314-729f14d90e39", "Luxury")
    );

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("packages", DUMMY_PACKAGES);
        return "home";
    }

    @GetMapping({"/login", "/register", "/forgot-password", "/reset-password", "/auth"})
    public String auth() {
        return "auth";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "tab", defaultValue = "upcoming") String tab, Model model) {
        model.addAttribute("tab", tab);
        return "dashboard";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("/booking")
    public String booking() {
        return "booking";
    }

    @GetMapping("/details")
    public String details(@RequestParam(value = "id", defaultValue = "1") Long id, Model model) {
        TourPackage selectedPackage = DUMMY_PACKAGES.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(DUMMY_PACKAGES.get(0));
        model.addAttribute("pkg", selectedPackage);
        return "details";
    }

    @GetMapping({"/search", "/packages"})
    public String search(Model model) {
        model.addAttribute("packages", DUMMY_PACKAGES);
        return "search";
    }

    @GetMapping("/success")
    public String success() {
        return "success";
    }
}
