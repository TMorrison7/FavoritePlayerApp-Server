package service;

import app.dto.teamdto.CollegeTeamRequest;
import app.dto.teamdto.TeamRequest;
import app.exception.ResourceNotFoundException;
import app.models.abstractEntities.Team;
import app.models.entities.College;
import app.repositories.TeamRepository;
import app.service.TeamService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @Test
    void partialUpdateAllowsNameToBeOmitted() {
        College team = College.builder().id(5L).name("State").city("Old City").build();
        CollegeTeamRequest request = new CollegeTeamRequest();
        request.setCity("New City");
        when(teamRepository.findById(5L)).thenReturn(Optional.of(team));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Team result = teamService.updatePartial(5L, request);

        assertEquals("State", result.getName());
        assertEquals("New City", result.getCity());
        verifyNoInteractions(validator);
    }

    @Test
    void partialUpdateRejectsBlankProvidedNameBeforeLoadingTeam() {
        CollegeTeamRequest request = new CollegeTeamRequest();
        request.setName(" ");
        ConstraintViolation<TeamRequest> violation = mock();
        when(validator.validateValue(TeamRequest.class, "name", " ")).thenReturn(Set.of(violation));

        assertThrows(ConstraintViolationException.class, () -> teamService.updatePartial(5L, request));

        verifyNoInteractions(teamRepository);
    }

    @Test
    void fullUpdateReplacesAllEditableFields() {
        Team team = College.builder()
                .id(5L)
                .name("Old Name")
                .city("Old City")
                .state("Ohio")
                .division("Old Division")
                .build();
        CollegeTeamRequest request = new CollegeTeamRequest();
        request.setName("New Name");
        request.setCity("New City");
        request.setColors(List.of("Blue", "White"));
        when(validator.validate(request)).thenReturn(Set.of());
        when(teamRepository.findById(5L)).thenReturn(Optional.of(team));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Team result = teamService.updateFull(5L, request);

        assertEquals("New Name", result.getName());
        assertEquals("New City", result.getCity());
        assertEquals(List.of("Blue", "White"), result.getColors());
        assertNull(result.getState());
        assertNull(result.getDivision());
    }

    @Test
    void getAllTeamsReturnsRequestedPage() {
        PageRequest pageable = PageRequest.of(2, 4);
        Team team = College.builder().id(6L).name("State").build();
        Page<Team> expected = new PageImpl<>(List.of(team), pageable, 9);
        when(teamRepository.findAll(pageable)).thenReturn(expected);

        Page<Team> result = teamService.getAllTeams(pageable);

        assertSame(expected, result);
        verify(teamRepository).findAll(pageable);
    }

    @Test
    void searchReturnsRequestedPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        CollegeTeamRequest request = new CollegeTeamRequest();
        Page<Team> expected = new PageImpl<>(List.of(), pageable, 0);
        when(teamRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expected);

        Page<Team> result = teamService.search(request, pageable);

        assertSame(expected, result);
        verify(teamRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void updatePartialThrowsNotFoundWhenTeamDoesNotExist() {
        CollegeTeamRequest request = new CollegeTeamRequest();
        when(teamRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> teamService.updatePartial(404L, request));
    }
}
