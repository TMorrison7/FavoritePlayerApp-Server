package repositories;

import app.models.abstractEntities.Player;
import app.repositories.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PlayerRepositoryFetchPlanTest {

    @Test
    void playerCollectionQueriesFetchTeams() throws NoSuchMethodException {
        assertFetchesTeam(PlayerRepository.class.getMethod("findAll"));
        assertFetchesTeam(PlayerRepository.class.getMethod("findAll", Pageable.class));
        assertFetchesTeam(PlayerRepository.class.getMethod("findAll", Specification.class));
        assertFetchesTeam(PlayerRepository.class.getMethod("findAll", Specification.class, Pageable.class));
    }

    private void assertFetchesTeam(Method method) {
        EntityGraph entityGraph = method.getAnnotation(EntityGraph.class);
        assertNotNull(entityGraph);
        assertArrayEquals(new String[]{"team"}, entityGraph.attributePaths());
    }
}
