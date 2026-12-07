package service;

import app.dto.playerdto.FootballRequest;
import app.dto.playerdto.PlayerRequest;
import app.exception.ResourceNotFoundException;
import app.models.abstractEntities.Player;
import app.models.entities.FootballPlayer;
import app.repositories.PlayerRepository;
import app.service.PlayerService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

        when(validator.validateValue(PlayerRequest.class, "firstName", "After")).thenReturn(Set.of());
        when(playerRepository.findById(2L)).thenReturn(Optional.of(mockPlayer));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Player result = playerService.updatePartial(2L, request);

        assertEquals("After", result.getFirstName());
        assertEquals("Player", result.getLastName());
        assertEquals("Ohio", result.getBirthState());
        verify(validator, never()).validate(request);
    }

    @Test
    void partialUpdateRejectsBlankProvidedRequiredNameBeforeLoadingPlayer() {
        FootballRequest request = new FootballRequest();
        request.setFirstName(" ");
        ConstraintViolation<PlayerRequest> violation = mock();
        when(validator.validateValue(PlayerRequest.class, "firstName", " ")).thenReturn(Set.of(violation));

        assertThrows(ConstraintViolationException.class, () -> playerService.updatePartial(2L, request));

        verifyNoInteractions(playerRepository);
    }

    @Test
    void fullUpdateReplacesAllEditableFields() {
        Player player = FootballPlayer.builder()
                .id(2L)
                .firstName("Before")
                .lastName("Player")
                .birthState("Ohio")
                .highSchool("Old School")
                .build();
        FootballRequest request = new FootballRequest();
        request.setFirstName("After");
        request.setLastName("Updated");
        request.setBirthCity("Columbus");
        when(validator.validate(request)).thenReturn(Set.of());
        when(playerRepository.findById(2L)).thenReturn(Optional.of(player));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Player result = playerService.updateFull(2L, request);

        assertEquals("After", result.getFirstName());
        assertEquals("Updated", result.getLastName());
        assertEquals("Columbus", result.getBirthCity());
        assertNull(result.getBirthState());
        assertNull(result.getHighSchool());
    }

    @Test
    void deleteLoadsThenDeletesEntity() {
        Player mockPlayer = FootballPlayer.builder().id(3L).firstName("Test").lastName("Player").build();
        when(playerRepository.findById(3L)).thenReturn(Optional.of(mockPlayer));

        playerService.delete(3L);

        verify(playerRepository).delete(mockPlayer);
    }

    @Test
    void getAllPlayersReturnsRequestedPage() {
        PageRequest pageable = PageRequest.of(1, 5);
        Player player = FootballPlayer.builder().id(5L).firstName("Test").lastName("Player").build();
        Page<Player> expected = new PageImpl<>(List.of(player), pageable, 6);
        when(playerRepository.findAll(pageable)).thenReturn(expected);

        Page<Player> result = playerService.getAllPlayers(pageable);

        assertSame(expected, result);
        verify(playerRepository).findAll(pageable);
    }

    @Test
    void searchReturnsRequestedPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        FootballRequest request = new FootballRequest();
        Page<Player> expected = new PageImpl<>(List.of(), pageable, 0);
        when(playerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expected);

        Page<Player> result = playerService.search(request, pageable);

        assertSame(expected, result);
        verify(playerRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void updatePartialThrowsNotFoundWhenPlayerDoesNotExist() {
        FootballRequest request = new FootballRequest();
        when(playerRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.updatePartial(404L, request));
    }
}
