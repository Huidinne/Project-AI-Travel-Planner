package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.dto.request.AssignRoleRequest;
import org.example.aitravelplanner_v01.entity.Category;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.CategoryRepository;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User regularUser;
    private Role adminRole;
    private Role userRole;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        adminRole = roleRepository.save(Role.builder().name("ROLE_ADMIN").description("Administrator").build());
        userRole = roleRepository.save(Role.builder().name("ROLE_USER").description("Regular User").build());

        adminUser = userRepository.save(User.builder()
                .firstName("Admin")
                .lastName("System")
                .email("admin@example.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .roles(new HashSet<>(Set.of(adminRole)))
                .isActive(true)
                .build());

        regularUser = userRepository.save(User.builder()
                .firstName("Regular")
                .lastName("User")
                .email("user@example.com")
                .passwordHash(passwordEncoder.encode("user123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .isActive(true)
                .build());
    }

    @Test
    @DisplayName("GET /api/v1/admin/users should return 403 Forbidden for non-admin user")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void getAllUsers_NonAdmin_Returns403Forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/admin/users should return user list for ROLE_ADMIN")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void getAllUsers_Admin_Success() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(2));
    }

    @Test
    @DisplayName("PATCH /api/v1/admin/users/{id}/suspend should deactivate user account in DB")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void suspendUser_Admin_Success_UpdatesDB() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/users/" + regularUser.getId() + "/suspend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isActive").value(false));

        User updatedUser = userRepository.findById(regularUser.getId()).orElseThrow();
        assertFalse(updatedUser.getIsActive());
    }

    @Test
    @DisplayName("PATCH /api/v1/admin/users/{id}/activate should reactivate user account in DB")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void activateUser_Admin_Success_UpdatesDB() throws Exception {
        regularUser.setIsActive(false);
        userRepository.save(regularUser);

        mockMvc.perform(patch("/api/v1/admin/users/" + regularUser.getId() + "/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isActive").value(true));

        User updatedUser = userRepository.findById(regularUser.getId()).orElseThrow();
        assertTrue(updatedUser.getIsActive());
    }

    @Test
    @DisplayName("PUT /api/v1/admin/users/assign-roles should update user roles in DB")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void assignRoles_Admin_Success_UpdatesUserRoles() throws Exception {
        AssignRoleRequest request = new AssignRoleRequest(regularUser.getId(), Set.of("ADMIN", "USER"));

        mockMvc.perform(put("/api/v1/admin/users/assign-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        User updatedUser = userRepository.findById(regularUser.getId()).orElseThrow();
        assertEquals(2, updatedUser.getRoles().size());
    }

    @Test
    @DisplayName("POST /api/v1/admin/categories should create category in DB")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void createCategory_Admin_Success_PersistsInDB() throws Exception {
        mockMvc.perform(post("/api/v1/admin/categories")
                        .param("name", "Ecotourism")
                        .param("slug", "ecotourism")
                        .param("iconUrl", "https://example.com/eco.png"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Ecotourism"))
                .andExpect(jsonPath("$.data.slug").value("ecotourism"));

        assertTrue(categoryRepository.existsBySlug("ecotourism"));
    }

    @Test
    @DisplayName("DELETE /api/v1/admin/categories/{id} should remove category from DB")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void deleteCategory_Admin_Success_RemovesFromDB() throws Exception {
        Category category = categoryRepository.save(Category.builder()
                .name("Historical")
                .slug("historical")
                .build());

        mockMvc.perform(delete("/api/v1/admin/categories/" + category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertFalse(categoryRepository.existsById(category.getId()));
    }

    @Test
    @DisplayName("GET /api/v1/admin/dashboard should return platform analytics for ROLE_ADMIN")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void getDashboardStatistics_Admin_Success() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalUsers").exists())
                .andExpect(jsonPath("$.data.monthlyGrowth").isArray());
    }
}
