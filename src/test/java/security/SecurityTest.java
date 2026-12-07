package security;

import app.config.SecurityConfig;
import app.controller.AuthController;
import app.controller.FavoriteController;
import app.controller.ProtectedController;
import app.Driver;
import app.repositories.UserRepository;
import app.service.FavoriteService;
import app.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, FavoriteController.class, ProtectedController.class})
@Import(SecurityConfig.class)
@ContextConfiguration(classes = Driver.class)
class SecurityTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private FavoriteService favoriteService;
    @MockitoBean private UserService userService;
    @MockitoBean private UserRepository userRepository;
    @MockitoBean private PasswordEncoder passwordEncoder;
    @MockitoBean private JwtEncoder jwtEncoder;
    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    void registrationIsPublic() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully!"));
    }

    @Test
    void loginIsPublic() throws Exception {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.empty());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials."));
    }

    @Test
    void unlistedRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/not-public"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void favoritesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/favorites"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminRouteRequiresAdminRole() throws Exception {
        when(jwtDecoder.decode("user-token")).thenReturn(jwt("user-token", "USER"));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer user-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminRoleClaimGrantsAdminAccess() throws Exception {
        when(jwtDecoder.decode("admin-token")).thenReturn(jwt("admin-token", "ADMIN"));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Access Granted: Welcome to the Secure Administration panel."));
    }

    @Test
    void userRoleCanReachUserRoutes() throws Exception {
        when(jwtDecoder.decode("user-token")).thenReturn(jwt("user-token", "USER"));

        mockMvc.perform(get("/api/user/profile")
                        .header("Authorization", "Bearer user-token"))
                .andExpect(status().isNotFound());
    }

    private Jwt jwt(String token, String role) {
        return Jwt.withTokenValue(token)
                .header("alg", "none")
                .claim("role", role)
                .build();
    }
}
