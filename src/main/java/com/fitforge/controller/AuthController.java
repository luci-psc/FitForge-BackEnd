package com.fitforge.controller;

import com.fitforge.business.AuthService;
import com.fitforge.business.PersonService;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.create.LoginRequest;
import com.fitforge.business.dto.retrieve.GetPersonResponse;
import com.fitforge.business.dto.retrieve.LoginResponse;
import com.fitforge.business.mapper.PersonDtoMapper;
import com.fitforge.domain.people.Person;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PersonService personService;
    private final PersonDtoMapper personDtoMapper;

    @PostMapping("/register")
    public ResponseEntity<GetPersonResponse> register(
            @Valid @RequestBody CreatePersonRequest request
    ) {
        Person created = personService.register(request);

        return ResponseEntity
                .created(URI.create("/people/" + created.getId()))
                .body(personDtoMapper.toResponse(created));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
