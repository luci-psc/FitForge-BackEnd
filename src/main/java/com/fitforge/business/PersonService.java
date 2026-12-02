package com.fitforge.business;

import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.update.ChangePasswordRequest;
import com.fitforge.business.dto.update.UpdatePersonRequest;
import com.fitforge.domain.people.Person;
import com.fitforge.enums.RoleType;

import java.util.List;

public interface PersonService {

    Person register(CreatePersonRequest request);

    Person update(Long id, UpdatePersonRequest request);

    Person changePassword(Long id, ChangePasswordRequest request);

    Person addRole(Long personId, AddRoleRequest request);

    Person removeRole(Long personId, RoleType type);

    Person assignCoach(Long clientId, Long coachId);

    Person removeCoach(Long clientId);

    Person getById(Long id);

    List<Person> getByRole(RoleType type);

    List<Person> getClientsOfCoach(Long coachId);

    void delete(Long id);
}
