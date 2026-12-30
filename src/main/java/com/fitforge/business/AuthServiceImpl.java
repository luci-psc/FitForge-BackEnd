package com.fitforge.business;

import com.fitforge.business.dto.create.LoginRequest;
import com.fitforge.business.dto.retrieve.LoginResponse;
import com.fitforge.domain.people.Person;
import com.fitforge.exceptions.InvalidCredentialsException;
import com.fitforge.persistence.interfaces.PersonRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
class AuthServiceImpl implements AuthService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    // Compared against when the email is unknown, so both failures take equally long.
    private final String unknownPersonHash;

    AuthServiceImpl(PersonRepository personRepository,
                    PasswordEncoder passwordEncoder,
                    TokenService tokenService) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.unknownPersonHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Optional<Person> person = personRepository.findByEmail(request.email());
        String hash = person.map(Person::getPassword).orElse(unknownPersonHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (person.isEmpty() || !passwordMatches) {
            throw new InvalidCredentialsException();
        }
        return tokenService.issue(person.get());
    }
}
