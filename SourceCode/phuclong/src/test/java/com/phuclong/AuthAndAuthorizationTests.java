package com.phuclong;

import com.phuclong.entity.Role;
import com.phuclong.entity.User;
import com.phuclong.repository.RoleRepository;
import com.phuclong.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthAndAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Role getOrCreateRole(String roleName) {
        return roleRepository.findByRoleNameIgnoreCase(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setRoleName(roleName);
            role.setDescription(roleName);
            return roleRepository.save(role);
        });
    }

    private User createTestUser(String roleName, String rawPassword, boolean active) {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        User user = new User();
        user.setRole(getOrCreateRole(roleName));
        user.setUsername("test_" + roleName.toLowerCase() + "_" + suffix);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFullName("Test " + roleName);
        user.setEmail("test_" + suffix + "@phuclong.local");
        user.setPhone("0901234567");
        user.setIsActive(active);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Test
    void loginAndRegisterPagesAreAccessibleToAnonymousUsers() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    void registerCustomerSucceedsWithValidInputAndHashesPassword() throws Exception {
        getOrCreateRole("CUSTOMER");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "cust_" + suffix;
        String email = "cust_" + suffix + "@example.com";

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Lê Hữu Nghĩa")
                        .param("username", username)
                        .param("email", email)
                        .param("phone", "0912345678")
                        .param("password", "Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("registerSuccess"));

        entityManager.flush();
        entityManager.clear();

        User saved = userRepository.findByUsernameWithRole(username).orElseThrow();
        assertThat(saved.getFullName()).isEqualTo("Lê Hữu Nghĩa");
        assertThat(saved.getRole().getRoleName()).isEqualToIgnoringCase("CUSTOMER");
        assertThat(saved.getIsActive()).isTrue();
        assertThat(saved.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("Strong@123", saved.getPassword())).isTrue();
    }

    @Test
    void registerRejectsDuplicateUsernameAndWeakPassword() throws Exception {
        User existing = createTestUser("CUSTOMER", "Strong@123", true);

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyễn Văn B")
                        .param("username", existing.getUsername())
                        .param("email", "unique_" + UUID.randomUUID().toString().substring(0, 6) + "@example.com")
                        .param("password", "Strong@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerRequest", "username"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyễn Văn C")
                        .param("username", "validuser_" + UUID.randomUUID().toString().substring(0, 6))
                        .param("email", "valid_" + UUID.randomUUID().toString().substring(0, 6) + "@example.com")
                        .param("password", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerRequest", "password"));
    }

    @Test
    void loginRedirectsBasedOnRoleAndHandlesFailures() throws Exception {
        User customer = createTestUser("CUSTOMER", "Pass@1234", true);
        User employee = createTestUser("EMPLOYEE", "Pass@1234", true);
        User manager = createTestUser("MANAGER", "Pass@1234", true);
        User admin = createTestUser("ADMIN", "Pass@1234", true);
        User disabled = createTestUser("CUSTOMER", "Pass@1234", false);

        mockMvc.perform(formLogin("/login").user(customer.getUsername()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // Can also log in with email
        mockMvc.perform(formLogin("/login").user(customer.getEmail()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(formLogin("/login").user(employee.getUsername()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/dashboard"));

        mockMvc.perform(formLogin("/login").user(manager.getUsername()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/dashboard"));

        mockMvc.perform(formLogin("/login").user(admin.getUsername()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/dashboard"));

        mockMvc.perform(formLogin("/login").user(customer.getUsername()).password("WrongPass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        mockMvc.perform(formLogin("/login").user(disabled.getUsername()).password("Pass@1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=disabled"));
    }

    @Test
    void roleBasedEndpointAuthorizationIsEnforced() throws Exception {
        // CUSTOMER cannot access staff or admin routes
        mockMvc.perform(get("/staff/dashboard")
                        .with(SecurityMockMvcRequestPostProcessors.user("cust").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // EMPLOYEE can access /staff/dashboard, forbidden on /staff/reports and /admin/**
        mockMvc.perform(get("/staff/dashboard")
                        .with(SecurityMockMvcRequestPostProcessors.user("emp").roles("EMPLOYEE")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/staff/reports")
                        .with(SecurityMockMvcRequestPostProcessors.user("emp").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/users")
                        .with(SecurityMockMvcRequestPostProcessors.user("emp").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());

        // MANAGER can access /staff/reports, forbidden on /admin/**
        mockMvc.perform(get("/staff/reports")
                        .with(SecurityMockMvcRequestPostProcessors.user("mgr").roles("MANAGER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users")
                        .with(SecurityMockMvcRequestPostProcessors.user("mgr").roles("MANAGER")))
                .andExpect(status().isForbidden());

        // ADMIN is not forbidden on /admin/** (404 since no controller exists yet, not 403)
        mockMvc.perform(get("/admin/users")
                        .with(SecurityMockMvcRequestPostProcessors.user("adm").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }
}
