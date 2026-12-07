package app.repositories;

import app.models.abstractEntities.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long>, JpaSpecificationExecutor<Player> {

    @Override
    @EntityGraph(attributePaths = "team")
    List<Player> findAll();

    @Override
    @EntityGraph(attributePaths = "team")
    Page<Player> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "team")
    List<Player> findAll(Specification<Player> specification);

    @Override
    @EntityGraph(attributePaths = "team")
    Page<Player> findAll(Specification<Player> specification, Pageable pageable);
}
