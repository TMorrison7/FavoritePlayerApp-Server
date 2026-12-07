package app.service;


import app.dto.playerdto.BasketballRequest;
import app.dto.playerdto.FootballRequest;
import app.dto.playerdto.PlayerRequest;
import app.exception.ResourceNotFoundException;
import app.models.abstractEntities.Player;
import app.models.entities.BasketballPlayer;
import app.models.entities.FootballPlayer;
import app.repositories.PlayerRepository;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Service
@AllArgsConstructor
public class PlayerService {


    private final PlayerRepository playerRepository;
    private final Validator validator;



    public Player create(PlayerRequest request){

        Player player;

        Set<ConstraintViolation<PlayerRequest>> violations = validator.validate(request);
        if(!violations.isEmpty()){
            throw new ConstraintViolationException(violations);
        }

        if(request instanceof FootballRequest footballDto){
            player = FootballPlayer.builder()
                    .firstName(footballDto.getFirstName())
                    .lastName(footballDto.getLastName())
                    .dateOfBirth(footballDto.getDateOfBirth())
                    .birthState(footballDto.getBirthState())
                    .birthCity(footballDto.getBirthCity())
                    .team(footballDto.getTeam())
                    .highSchool(footballDto.getHighSchool())
                    .sport(footballDto.getClass().getAnnotation(JsonTypeName.class).value())
                    .build();
        } else if (request instanceof BasketballRequest basketballDto){
            player = BasketballPlayer.builder()
                    .firstName(basketballDto.getFirstName())
                    .lastName(basketballDto.getLastName())
                    .dateOfBirth(basketballDto.getDateOfBirth())
                    .birthState(basketballDto.getBirthState())
                    .birthCity(basketballDto.getBirthCity())
                    .team(basketballDto.getTeam())
                    .highSchool(basketballDto.getHighSchool())
                    .sport(basketballDto.getClass().getAnnotation(JsonTypeName.class).value())
                    .build();
        } else {
            throw new IllegalArgumentException("Unknown player type");
        }

        return playerRepository.save(player);
    }

    public List<Player> search(PlayerRequest request) {
        return playerRepository.findAll(buildSearchSpecification(request));
    }

    public Page<Player> search(PlayerRequest request, Pageable pageable) {
        return playerRepository.findAll(buildSearchSpecification(request), pageable);
    }

    private Specification<Player> buildSearchSpecification(PlayerRequest request) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();
            if (request.getFirstName() != null) predicates.add(cb.equal(root.get("firstName"), request.getFirstName()));
            if (request.getLastName() != null) predicates.add(cb.equal(root.get("lastName"), request.getLastName()));
            if (request.getDateOfBirth() != null) predicates.add(cb.equal(root.get("dateOfBirth"), request.getDateOfBirth()));
            if (request.getBirthState() != null) predicates.add(cb.equal(root.get("birthState"), request.getBirthState()));
            if (request.getBirthCity() != null) predicates.add(cb.equal(root.get("birthCity"), request.getBirthCity()));
            if (request.getTeam() != null) predicates.add(cb.equal(root.get("team"), request.getTeam()));
            if (request.getHighSchool() != null) predicates.add(cb.equal(root.get("highSchool"), request.getHighSchool()));
            JsonTypeName typeName = request.getClass().getAnnotation(JsonTypeName.class);
            if (typeName != null) predicates.add(cb.equal(root.get("sport"), typeName.value()));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
    
    public List<Player> getAllPlayers(){
        return playerRepository.findAll();
    }

    public Page<Player> getAllPlayers(Pageable pageable){
        return playerRepository.findAll(pageable);
    }

    public Player getPlayerById(Long id){
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Player with ID: %d not found.", id)));
    }

    public Player updateFull(Long id, PlayerRequest request){
        validate(request);
        Player currentPlayer = playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Player with ID: %d not found.", id)));
        applyFullUpdate(currentPlayer, request);
        return playerRepository.save(currentPlayer);
    }

    public Player updatePartial(Long id, PlayerRequest request){
        validatePartial(request);
        Player currentPlayer = playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Player with ID: %d not found.", id)));
        applyPartialUpdate(currentPlayer, request);
        return playerRepository.save(currentPlayer);
    }
    public void delete(Long id){
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Player with ID: %d not found.", id)));
        playerRepository.delete(player);
    }

    private void validate(PlayerRequest request) {
        Set<ConstraintViolation<PlayerRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
    }

    private void validatePartial(PlayerRequest request) {
        Set<ConstraintViolation<PlayerRequest>> violations = new HashSet<>();
        if (request.getFirstName() != null) {
            violations.addAll(validator.validateValue(PlayerRequest.class, "firstName", request.getFirstName()));
        }
        if (request.getLastName() != null) {
            violations.addAll(validator.validateValue(PlayerRequest.class, "lastName", request.getLastName()));
        }
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
    }

    private void applyFullUpdate(Player player, PlayerRequest request) {
        player.setFirstName(request.getFirstName());
        player.setLastName(request.getLastName());
        player.setDateOfBirth(request.getDateOfBirth());
        player.setBirthState(request.getBirthState());
        player.setBirthCity(request.getBirthCity());
        player.setTeam(request.getTeam());
        player.setHighSchool(request.getHighSchool());
    }

    private void applyPartialUpdate(Player player, PlayerRequest request) {
        if (request.getFirstName() != null) player.setFirstName(request.getFirstName());
        if (request.getLastName() != null) player.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null) player.setDateOfBirth(request.getDateOfBirth());
        if (request.getBirthState() != null) player.setBirthState(request.getBirthState());
        if (request.getBirthCity() != null) player.setBirthCity(request.getBirthCity());
        if (request.getTeam() != null) player.setTeam(request.getTeam());
        if (request.getHighSchool() != null) player.setHighSchool(request.getHighSchool());
    }
}
