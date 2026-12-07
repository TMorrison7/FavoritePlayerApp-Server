package app.service;


import app.dto.teamdto.CollegeTeamRequest;
import app.dto.teamdto.ProTeamRequest;
import app.dto.teamdto.TeamRequest;
import app.exception.ResourceNotFoundException;
import app.models.abstractEntities.Team;
import app.models.entities.College;
import app.models.entities.ProTeam;
import app.repositories.TeamRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final Validator validator;

    public Team create(TeamRequest request){
        Team team;

        Set<ConstraintViolation<TeamRequest>> violations = validator.validate(request);
        if(!violations.isEmpty()){
            throw new ConstraintViolationException(violations);
        }

        if(request instanceof ProTeamRequest proTeamRequest){
            team = ProTeam.builder()
                    .name(proTeamRequest.getName())
                    .city(proTeamRequest.getCity())
                    .state(proTeamRequest.getState())
                    .colors(proTeamRequest.getColors())
                    .division(proTeamRequest.getDivision())
                    .build();
        }
        else if(request instanceof CollegeTeamRequest collegeTeamRequest){
            team = College.builder()
                    .name(collegeTeamRequest.getName())
                    .city(collegeTeamRequest.getCity())
                    .state(collegeTeamRequest.getState())
                    .colors(collegeTeamRequest.getColors())
                    .division(collegeTeamRequest.getDivision())
                    .build();
        }
        else {
            throw new IllegalArgumentException("Unknown team type");
        }



        return teamRepository.save(team);
    }

    public List<Team> search(TeamRequest request){
        return teamRepository.findAll(buildSearchSpecification(request));
    }

    public Page<Team> search(TeamRequest request, Pageable pageable){
        return teamRepository.findAll(buildSearchSpecification(request), pageable);
    }

    private Specification<Team> buildSearchSpecification(TeamRequest request) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();
            if (request.getName() != null) predicates.add(cb.equal(root.get("name"), request.getName()));
            if (request.getCity() != null) predicates.add(cb.equal(root.get("city"), request.getCity()));
            if (request.getState() != null) predicates.add(cb.equal(root.get("state"), request.getState()));
            if (request.getColors() != null) predicates.add(cb.equal(root.get("colors"), request.getColors()));
            if (request.getDivision() != null) predicates.add(cb.equal(root.get("division"), request.getDivision()));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }

    public List<Team> getAllTeams(){
        return teamRepository.findAll();
    }

    public Page<Team> getAllTeams(Pageable pageable){
        return teamRepository.findAll(pageable);
    }

    public Team getTeamById(long id){
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Team with ID: %d not found.", id)));
    }

    public Team updateFull(Long id, TeamRequest request){
        validate(request);
        Team currentTeam = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Team with ID: %d not found.", id)));
        currentTeam.setName(request.getName());
        currentTeam.setCity(request.getCity());
        currentTeam.setState(request.getState());
        currentTeam.setColors(request.getColors());
        currentTeam.setDivision(request.getDivision());
        return teamRepository.save(currentTeam);
    }

    public Team updatePartial(Long id, TeamRequest request){
        validatePartial(request);
        Team currentTeam = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Team with ID: %d not found.", id)));
        if (request.getName() != null) currentTeam.setName(request.getName());
        if (request.getCity() != null) currentTeam.setCity(request.getCity());
        if (request.getState() != null) currentTeam.setState(request.getState());
        if (request.getColors() != null) currentTeam.setColors(request.getColors());
        if (request.getDivision() != null) currentTeam.setDivision(request.getDivision());
        return teamRepository.save(currentTeam);
    }

    public void delete(Long id){
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Team with ID: %d not found.", id)));
        teamRepository.delete(team);
    }

    private void validate(TeamRequest request) {
        Set<ConstraintViolation<TeamRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
    }

    private void validatePartial(TeamRequest request) {
        if (request.getName() != null) {
            Set<ConstraintViolation<TeamRequest>> violations =
                    validator.validateValue(TeamRequest.class, "name", request.getName());
            if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
        }
    }

}
