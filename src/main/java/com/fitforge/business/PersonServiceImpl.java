package com.fitforge.business;

import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.update.ChangePasswordRequest;
import com.fitforge.business.dto.update.UpdatePersonRequest;
import com.fitforge.domain.people.Coach;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.people.PersonRole;
import com.fitforge.enums.RoleType;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final WorkoutAssignmentRepository workoutAssignmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<RoleType, PersonRoleFactory> roleFactories;

    public PersonServiceImpl(PersonRepository personRepository,
                             WorkoutAssignmentRepository workoutAssignmentRepository,
                             PasswordEncoder passwordEncoder,
                             List<PersonRoleFactory> factories) {
        this.personRepository = personRepository;
        this.workoutAssignmentRepository = workoutAssignmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleFactories = new EnumMap<>(RoleType.class);

        for (PersonRoleFactory factory : factories) {
            PersonRoleFactory clash = roleFactories.put(factory.supports(), factory);
            if (clash != null) {
                throw new IllegalStateException(
                        "Two factories claim the role " + factory.supports() + ": "
                                + clash.getClass().getSimpleName() + " and "
                                + factory.getClass().getSimpleName());
            }
        }
    }

    @Override
    public Person register(CreatePersonRequest request) {
        if (personRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("That email address is already registered");
        }

        Person person = new Person(
                request.firstName(),
                request.lastName(),
                request.email(),
                passwordEncoder.encode(request.password())
        );

        return personRepository.save(person);
    }

    @Override
    public Person update(Long id, UpdatePersonRequest request) {
        Person person = find(id);

        if (request.firstName() != null) {
            person.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            person.setLastName(request.lastName());
        }
        if (request.email() != null && !request.email().equals(person.getEmail())) {
            if (personRepository.existsByEmail(request.email())) {
                throw new IllegalArgumentException("That email address is already registered");
            }
            person.setEmail(request.email());
        }

        return personRepository.save(person);
    }

    @Override
    public Person changePassword(Long id, ChangePasswordRequest request) {
        Person person = find(id);

        if (!passwordEncoder.matches(request.currentPassword(), person.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        person.setPassword(passwordEncoder.encode(request.newPassword()));
        return personRepository.save(person);
    }

    @Override
    public Person addRole(Long personId, AddRoleRequest request) {
        Person person = find(personId);

        PersonRoleFactory factory = roleFactories.get(request.role());
        if (factory == null) {
            throw new IllegalArgumentException("No such role: " + request.role());
        }

        PersonRole role = factory.create(personId, request);
        person.assignRole(role);

        return personRepository.save(person);
    }

    @Override
    public Person removeRole(Long personId, RoleType type) {
        Person person = find(personId);
        person.removeRole(type);
        return personRepository.save(person);
    }

    @Override
    public Person assignCoach(Long clientId, Long coachId) {
        Person client = find(clientId);
        Person coachPerson = find(coachId);

        IndividualUser individualUser = client.individualUser()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only an individual user can be coached"));
        Coach coach = coachPerson.coach()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Person " + coachId + " is not a coach"));

        coach.addClient(individualUser);

        return personRepository.save(client);
    }

    @Override
    public Person removeCoach(Long clientId) {
        Person client = find(clientId);

        IndividualUser individualUser = client.individualUser()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only an individual user can be coached"));
        if (!individualUser.isClient()) {
            throw new IllegalArgumentException("That individual user has no coach");
        }

        Long formerCoachId = individualUser.getCoachId();
        individualUser.clearCoach();
        Person saved = personRepository.save(client);

        // Leaving a coach ends their program: the workouts that coach assigned go with it,
        // so the coach isn't left with assignments for someone who is no longer their client.
        workoutAssignmentRepository.deleteByClientIdAndAssignedById(clientId, formerCoachId);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Person getById(Long id) {
        return find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Person> getByRole(RoleType type) {
        return personRepository.findByRole(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Person> getClientsOfCoach(Long coachId) {
        Person coachPerson = find(coachId);
        if (!coachPerson.hasRole(RoleType.COACH)) {
            throw new IllegalArgumentException("Person " + coachId + " is not a coach");
        }
        return personRepository.findClientsOfCoach(coachId);
    }

    @Override
    public void delete(Long id) {
        if (personRepository.findById(id).isEmpty()) {
            throw new NotFoundException("Person", id);
        }
        personRepository.deleteById(id);
    }

    private Person find(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Person", id));
    }
}
