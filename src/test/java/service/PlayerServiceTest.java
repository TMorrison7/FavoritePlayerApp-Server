package service;

import app.models.User;
import app.models.abstractEntities.Player;
import app.dto.playerdto.FootballRequest;
import app.models.entities.FootballPlayer;
import app.repositories.PlayerRepository;
import app.service.PlayerService;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlayerServiceTest {
    @Mock private PlayerRepository playerRepository;
    @Mock private Validator validator;
    @InjectMocks private PlayerService playerService;

    @Test
    void test() {
        Player mockPlayer = FootballPlayer.builder()
                .id(1L)
                .firstName("Hello")
                .lastName("World")
                .build();

        Mockito.when(playerRepository.findById(1L)).thenReturn(Optional.of(mockPlayer));

        Player result = playerService.getPlayerById(1L);
        assertEquals("Hello", result.getFirstName());
    }

    @Test
    void partialUpdatePreservesUnspecifiedFields() {
        Player mockPlayer = FootballPlayer.builder()
                .id(2L)
                .firstName("Before")
                .lastName("Player")
                .birthState("Ohio")
                .build();
        FootballRequest request = new FootballRequest();
        request.setFirstName("After");

        when(validator.validate(request)).thenReturn(Set.of());
        when(playerRepository.findById(2L)).thenReturn(Optional.of(mockPlayer));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Player result = playerService.updatePartial(2L, request);

        assertEquals("After", result.getFirstName());
        assertEquals("Player", result.getLastName());
        assertEquals("Ohio", result.getBirthState());
    }

    @Test
    void deleteLoadsThenDeletesEntity() {
        Player mockPlayer = FootballPlayer.builder().id(3L).firstName("Test").lastName("Player").build();
        when(playerRepository.findById(3L)).thenReturn(Optional.of(mockPlayer));

        playerService.delete(3L);

        verify(playerRepository).delete(mockPlayer);
    }
}
