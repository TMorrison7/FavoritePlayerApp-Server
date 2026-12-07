package app.repositories;

import app.models.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findAllByUserUsernameOrderByIdAsc(String username);

    Optional<Favorite> findByIdAndUserUsername(Long id, String username);

    Optional<Favorite> findByUserUsernameAndPlayer_Id(String username, long playerId);

    Optional<Favorite> findByUserUsernameAndTeam_Id(String username, long teamId);
}
