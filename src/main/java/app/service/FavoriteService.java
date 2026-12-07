package app.service;

import app.dto.favoritedto.FavoriteRequest;
import app.dto.favoritedto.FavoriteResponse;
import app.dto.favoritedto.FavoriteType;
import app.exception.ResourceNotFoundException;
import app.models.Favorite;
import app.models.User;
import app.models.abstractEntities.Player;
import app.models.abstractEntities.Team;
import app.repositories.FavoriteRepository;
import app.repositories.PlayerRepository;
import app.repositories.TeamRepository;
import app.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getFavorites() {
        String username = currentUsername();
        return favoriteRepository.findAllByUserUsernameOrderByIdAsc(username).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FavoriteResponse addFavorite(FavoriteRequest request) {
        String username = currentUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        switch (request.type()) {
            case PLAYER -> {
                Player player = playerRepository.findById(request.targetId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                String.format("Player with ID: %d not found.", request.targetId())));
                Optional<Favorite> existing = favoriteRepository
                        .findByUserUsernameAndPlayer_Id(username, player.getId());
                if (existing.isPresent()) {
                    return toResponse(existing.get());
                }
                favorite.setPlayer(player);
            }
            case TEAM -> {
                Team team = teamRepository.findById(request.targetId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                String.format("Team with ID: %d not found.", request.targetId())));
                Optional<Favorite> existing = favoriteRepository
                        .findByUserUsernameAndTeam_Id(username, team.getId());
                if (existing.isPresent()) {
                    return toResponse(existing.get());
                }
                favorite.setTeam(team);
            }
        }
        return toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public void deleteFavorite(Long favoriteId) {
        Favorite favorite = favoriteRepository.findByIdAndUserUsername(favoriteId, currentUsername())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Favorite with ID: %d not found.", favoriteId)));
        favoriteRepository.delete(favorite);
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new AuthenticationCredentialsNotFoundException("An authenticated user is required.");
        }
        return authentication.getName();
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        if (favorite.getPlayer() != null && favorite.getTeam() == null) {
            return new FavoriteResponse(favorite.getId(), FavoriteType.PLAYER, favorite.getPlayer().getId());
        }
        if (favorite.getTeam() != null && favorite.getPlayer() == null) {
            return new FavoriteResponse(favorite.getId(), FavoriteType.TEAM, favorite.getTeam().getId());
        }
        throw new IllegalStateException("Favorite must reference exactly one player or team.");
    }
}
