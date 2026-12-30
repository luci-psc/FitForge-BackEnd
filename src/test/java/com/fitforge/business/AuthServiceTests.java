package com.fitforge.business;

import com.fitforge.business.dto.create.LoginRequest;
import com.fitforge.business.dto.retrieve.LoginResponse;
import com.fitforge.domain.people.Person;
import com.fitforge.exceptions.InvalidCredentialsException;
import com.fitforge.persistence.interfaces.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    @Mock private PersonRepository personRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private TokenService tokenService;

    private AuthServiceImpl authService;

    private final Person ada = new Person(1L, "Ada", "Lovelace", "ada@example.com", "stored-hash");

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn("unknown-person-hash");
        authService = new AuthServiceImpl(personRepository, passwordEncoder, tokenService);
    }

    @Test
    void correctCredentialsReturnATokenForThatPerson() {
        LoginResponse issued = new LoginResponse("token", "Bearer", 60);
        when(personRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(ada));
        when(passwordEncoder.matches("password1", "stored-hash")).thenReturn(true);
        when(tokenService.issue(ada)).thenReturn(issued);

        assertThat(authService.login(new LoginRequest("ada@example.com", "password1"))).isEqualTo(issued);
    }

    @Test
    void wrongPasswordIsRefusedWithoutIssuingAToken() {
        when(personRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(ada));
        when(passwordEncoder.matches("wrong1234", "stored-hash")).thenReturn(false);
        LoginRequest request = new LoginRequest("ada@example.com", "wrong1234");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(tokenService);
    }

    @Test
    void unknownEmailStillComparesAHashAndIsRefused() {
        when(personRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());
        // Even if the stand-in hash matched, there is nobody to log in.
        when(passwordEncoder.matches("password1", "unknown-person-hash")).thenReturn(true);
        LoginRequest request = new LoginRequest("nobody@example.com", "password1");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(passwordEncoder).matches("password1", "unknown-person-hash");
        verifyNoInteractions(tokenService);
    }
}
