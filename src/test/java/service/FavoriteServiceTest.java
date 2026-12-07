package service;

import app.dto.favoritedto.FavoriteRequest;
import app.dto.favoritedto.FavoriteResponse;
import app.dto.favoritedto.FavoriteType;
import app.exception.ResourceNotFoundException;
import app.models.Favorite;
import app.models.User;
import app.models.entities.FootballPlayer;
import app.models.entities.College;
import app.repositories.FavoriteRepository;
import app.repositories.PlayerRepository;
import app.repositories.TeamRepository;
import app.repositories.UserRepository;
import app.service.FavoriteService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {
    @Mock private FavoriteRepository favoriteRepository;
    @Mock private UserRepository userRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private TeamRepository teamRepository;
    @InjectMocks private FavoriteService favoriteService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listReadsOnlyTheAuthenticatedUsersFavorites() {
        authenticateAs("alice");
        Favorite favorite = new Favorite();
        favorite.setId(5L);
        favorite.setPlayer(FootballPlayer.builder().id(17L).firstName("Ada").lastName("Player").build());
        when(favoriteRepository.findAllByUserUsernameOrderByIdAsc("alice")).thenReturn(List.of(favorite));

        List<FavoriteResponse> result = favoriteService.getFavorites();

        assertEquals(List.of(new FavoriteResponse(5L, FavoriteType.PLAYER, 17L)), result);
        verify(favoriteRepository).findAllByUserUsernameOrderByIdAsc("alice");
    }

    @Test
    void deleteCannotLoadOrRemoveAnotherUsersFavorite() {
        authenticateAs("alice");
        when(favoriteRepository.findByIdAndUserUsername(9L, "alice")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> favoriteService.deleteFavorite(9L));

        verify(favoriteRepository).findByIdAndUserUsername(9L, "alice");
        verify(favoriteRepository, never()).delete(any(Favorite.class));
    }

    @Test
    void deleteRemovesFavoriteOwnedByAuthenticatedUser() {
        authenticateAs("alice");
        Favorite favorite = new Favorite();
        favorite.setId(9L);
        favorite.setPlayer(FootballPlayer.builder().id(17L).firstName("Ada").lastName("Player").build());
        when(favoriteRepository.findByIdAndUserUsername(9L, "alice")).thenReturn(Optional.of(favorite));

        favoriteService.deleteFavorite(9L);

        verify(favoriteRepository).findByIdAndUserUsername(9L, "alice");
        verify(favoriteRepository).delete(favorite);
    }

    @Test
    void rejectsRequestsWithoutAuthenticationBeforeRepositoryAccess() {
        SecurityContextHolder.clearContext();

        assertThrows(AuthenticationCredentialsNotFoundException.class, favoriteService::getFavorites);
        verifyNoInteractions(favoriteRepository, userRepository, playerRepository, teamRepository);
    }

    @Test
    void rejectsAnonymousRequestsBeforeRepositoryAccess() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "test-key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThrows(AuthenticationCredentialsNotFoundException.class, favoriteService::getFavorites);
        verifyNoInteractions(favoriteRepository, userRepository, playerRepository, teamRepository);
    }

    @Test
    void addingFavoriteAssignsTheAuthenticatedUserAsOwner() {
        authenticateAs("alice");
        User user = User.builder().id(3L).username("alice").password("encoded").build();
        FootballPlayer player = FootballPlayer.builder().id(17L).firstName("Ada").lastName("Player").build();
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(playerRepository.findById(17L)).thenReturn(Optional.of(player));
        when(favoriteRepository.findByUserUsernameAndPlayer_Id("alice", 17L)).thenReturn(Optional.empty());
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(invocation -> {
            Favorite saved = invocation.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        FavoriteResponse result = favoriteService.addFavorite(new FavoriteRequest(FavoriteType.PLAYER, 17L));

        assertEquals(new FavoriteResponse(5L, FavoriteType.PLAYER, 17L), result);
        ArgumentCaptor<Favorite> favoriteCaptor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteRepository).save(favoriteCaptor.capture());
        assertSame(user, favoriteCaptor.getValue().getUser());
        assertSame(player, favoriteCaptor.getValue().getPlayer());
    }

    @Test
    void addingTeamFavoriteAssignsTheAuthenticatedUserAsOwner() {
        authenticateAs("alice");
        User user = User.builder().id(3L).username("alice").password("encoded").build();
        College team = College.builder().id(12L).name("State").build();
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(teamRepository.findById(12L)).thenReturn(Optional.of(team));
        when(favoriteRepository.findByUserUsernameAndTeam_Id("alice", 12L)).thenReturn(Optional.empty());
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(invocation -> {
            Favorite saved = invocation.getArgument(0);
            saved.setId(6L);
            return saved;
        });

        FavoriteResponse result = favoriteService.addFavorite(new FavoriteRequest(FavoriteType.TEAM, 12L));

        assertEquals(new FavoriteResponse(6L, FavoriteType.TEAM, 12L), result);
        ArgumentCaptor<Favorite> favoriteCaptor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteRepository).save(favoriteCaptor.capture());
        assertSame(user, favoriteCaptor.getValue().getUser());
        assertSame(team, favoriteCaptor.getValue().getTeam());
    }

    private void authenticateAs(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(username, "unused", List.of()));
    }
}
