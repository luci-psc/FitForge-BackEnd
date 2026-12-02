package com.fitforge.controller;

import com.fitforge.business.PersonService;
import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.retrieve.GetPersonResponse;
import com.fitforge.business.dto.update.ChangePasswordRequest;
import com.fitforge.business.dto.update.UpdatePersonRequest;
import com.fitforge.business.mapper.PersonDtoMapper;
import com.fitforge.domain.people.Person;
import com.fitforge.enums.RoleType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/people")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;
    private final PersonDtoMapper personDtoMapper;

    @PostMapping
    public ResponseEntity<GetPersonResponse> register(
            @Valid @RequestBody CreatePersonRequest request
    ) {
        Person created = personService.register(request);

        return ResponseEntity
                .created(URI.create("/people/" + created.getId()))
                .body(personDtoMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public GetPersonResponse getById(@PathVariable Long id) {
        return personDtoMapper.toResponse(personService.getById(id));
    }

    @GetMapping
    public List<GetPersonResponse> getByRole(@RequestParam RoleType role) {
        return toResponses(personService.getByRole(role));
    }

    @PatchMapping("/{id}")
    public GetPersonResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePersonRequest request
    ) {
        return personDtoMapper.toResponse(personService.update(id, request));
    }

    @PutMapping("/{id}/password")
    public GetPersonResponse changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        return personDtoMapper.toResponse(personService.changePassword(id, request));
    }

    @PostMapping("/{id}/roles")
    public GetPersonResponse addRole(
            @PathVariable Long id,
            @Valid @RequestBody AddRoleRequest request
    ) {
        return personDtoMapper.toResponse(personService.addRole(id, request));
    }

    @DeleteMapping("/{id}/roles/{role}")
    public GetPersonResponse removeRole(@PathVariable Long id, @PathVariable RoleType role) {
        return personDtoMapper.toResponse(personService.removeRole(id, role));
    }

    @PutMapping("/{clientId}/coach")
    public GetPersonResponse assignCoach(
            @PathVariable Long clientId,
            @RequestParam Long coachId
    ) {
        return personDtoMapper.toResponse(personService.assignCoach(clientId, coachId));
    }

    @DeleteMapping("/{clientId}/coach")
    public GetPersonResponse removeCoach(@PathVariable Long clientId) {
        return personDtoMapper.toResponse(personService.removeCoach(clientId));
    }

    @GetMapping("/{coachId}/clients")
    public List<GetPersonResponse> getClients(@PathVariable Long coachId) {
        return toResponses(personService.getClientsOfCoach(coachId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        personService.delete(id);
    }

    private List<GetPersonResponse> toResponses(List<Person> people) {
        return people.stream()
                .map(personDtoMapper::toResponse)
                .toList();
    }
}
