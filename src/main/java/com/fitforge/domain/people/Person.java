package com.fitforge.domain.people;

import com.fitforge.enums.RoleType;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.EnumSet;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 *
 * <p>What a person can <em>do</em> depends on the roles they hold, and they may hold more than
 * one: a coach who also trains themselves is one person with both. Roles are reached through the
 * person rather than stored separately, which is what keeps the person's own details owned in a
 * single place.
 */
@Getter
public class Person {
    private final Long id;
    private String firstName;
    private String lastName;

    private String email;
    private String password;

    @Getter(AccessLevel.NONE)
    private Coach coach;

    @Getter(AccessLevel.NONE)
    private IndividualUser individualUser;

    public Person(String firstName, String lastName, String email, String password) {
        this(null, firstName, lastName, email, password);
    }
    //points to the one below

    public Person(Long id, String firstName, String lastName, String email, String password) {
        this.id = id;
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPassword(password);
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name must not be blank");
        }
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        if(lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name must not be blank");
        }
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        if(email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Email must be in the format name@domain.tld");
        }
        this.email = email;
    }

    // Holds the hash. The rules for the real password are checked on the request, before hashing.
    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        this.password = password;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Optional<Coach> coach() {
        return Optional.ofNullable(coach);
    }

    public Optional<IndividualUser> individualUser() {
        return Optional.ofNullable(individualUser);
    }

    public void assignRole(PersonRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }
        if (!Objects.equals(id, role.getPersonId())) {
            throw new IllegalArgumentException("That role belongs to a different person");
        }
        if (hasRole(role.type())) {
            throw new IllegalArgumentException("Person already has the role " + role.type());
        }

        switch (role) {
            case Coach c -> this.coach = c;
            case IndividualUser u -> this.individualUser = u;
        }
    }

    public void removeRole(RoleType type) {
        if (!hasRole(type)) {
            throw new IllegalArgumentException("Person does not have the role " + type);
        }

        switch (type) {
            case COACH -> this.coach = null;
            case INDIVIDUAL_USER -> this.individualUser = null;
        }
    }

    public boolean hasRole(RoleType type) {
        return switch (type) {
            case COACH -> coach != null;
            case INDIVIDUAL_USER -> individualUser != null;
        };
    }

    public Set<RoleType> roles() {
        Set<RoleType> held = EnumSet.noneOf(RoleType.class);
        if (coach != null) {
            held.add(RoleType.COACH);
        }
        if (individualUser != null) {
            held.add(RoleType.INDIVIDUAL_USER);
        }
        return Collections.unmodifiableSet(held);
    }
}
