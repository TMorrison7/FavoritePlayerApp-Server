package controller;

import app.controller.AuthController;
import app.dto.userdto.RegisterRequest;
import app.repositories.UserRepository;
import app.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Mock private UserService userService;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtEncoder jwtEncoder;
    @InjectMocks private AuthController authController;

    @Test
    void registerUserReturnsCreatedAfterSaving() {
        RegisterRequest request = new RegisterRequest("alice", "password");

        ResponseEntity<String> response = authController.registerUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User registered successfully!", response.getBody());
        verify(userService).registerUser(request);
    }

    @Test
    void registerUserReturnsBadRequestWhenUsernameIsAlreadyTaken() {
        RegisterRequest request = new RegisterRequest("alice", "password");
        doThrow(new DataIntegrityViolationException("duplicate username"))
                .when(userService).registerUser(request);

        ResponseEntity<String> response = authController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Username already taken.", response.getBody());
    }
}
