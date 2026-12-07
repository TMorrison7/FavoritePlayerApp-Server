package app.controller;


import app.dto.teamdto.TeamRequest;
import app.models.abstractEntities.Team;
import app.service.TeamService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teams")
@AllArgsConstructor
public class TeamController {

    private TeamService teamService;

    @PostMapping("/create")
    public ResponseEntity<Team> create(@Valid @RequestBody TeamRequest teamRequest){
        Team team = teamService.create(teamRequest);
        return new ResponseEntity<>(team, HttpStatus.CREATED);
    }

    @PostMapping("/search")
    public ResponseEntity<List<Team>> search(@RequestBody TeamRequest request){
        List<Team> teams = teamService.search(request);
        return ResponseEntity.ok(teams);
    }
    @PostMapping("/search/page")
    public ResponseEntity<Page<Team>> searchPage(@RequestBody TeamRequest request,
                                                  @PageableDefault(size = 20) Pageable pageable){
        return ResponseEntity.ok(teamService.search(request, pageable));
    }

    @GetMapping
    public ResponseEntity<List<Team>> getAll(){
        List<Team> teams = teamService.getAllTeams();
        return ResponseEntity.ok(teams);
    }
    @GetMapping("/page")
    public ResponseEntity<Page<Team>> getPage(@PageableDefault(size = 20) Pageable pageable){
        return ResponseEntity.ok(teamService.getAllTeams(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> getTeamById(@PathVariable Long id){
        Team team = teamService.getTeamById(id);
        return ResponseEntity.ok(team);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Team> updateFull(@PathVariable Long id, @RequestBody TeamRequest request){
        Team team = teamService.updateFull(id, request);
        return ResponseEntity.ok(team);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Team> updatePartial(@PathVariable Long id, @RequestBody TeamRequest request){
        Team team = teamService.updatePartial(id, request);
        return ResponseEntity.ok(team);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        teamService.delete(id);
        return ResponseEntity.noContent().build();
    }




}
