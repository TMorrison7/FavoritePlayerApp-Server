package service;

import app.dto.teamdto.CollegeTeamRequest;
import app.models.abstractEntities.Team;
import app.models.entities.College;
import app.repositories.TeamRepository;
import app.service.TeamService;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {
    @Mock private TeamRepository teamRepository;
    @Mock private Validator validator;
    @InjectMocks private TeamService teamService;

    @Test
    void createUsesCollegeEntityForCollegeTeamRequest() {
        CollegeTeamRequest request = new CollegeTeamRequest();
        request.setName("State");
        when(validator.validate(request)).thenReturn(Set.of());
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Team result = teamService.create(request);

        assertInstanceOf(College.class, result);
        assertEquals("State", result.getName());
    }

    @Test
    void deleteLoadsThenDeletesEntityInsteadOfUsingTwoQueries() {
        College team = College.builder().id(4L).name("State").build();
        when(teamRepository.findById(4L)).thenReturn(Optional.of(team));

        teamService.delete(4L);

        verify(teamRepository).delete(team);
    }
}
